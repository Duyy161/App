package com.example.receiver

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.data.Task
import java.util.Calendar

object TaskAlarmScheduler {

    @SuppressLint("ScheduleExactAlarm")
    fun scheduleAlarm(context: Context, task: Task) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        
        val triggerTimeMs = calculateNextTriggerTime(task)
        Log.d("TaskAlarmScheduler", "Scheduling alarm for task ${task.id} (${task.title}) at ${java.util.Date(triggerTimeMs)}")

        val intent = Intent(context, TaskAlarmReceiver::class.java).apply {
            putExtra("TASK_ID", task.id)
            putExtra("TASK_TITLE", task.title)
            putExtra("TASK_CATEGORY", task.category)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            task.id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Allows alarm to run even in Doze/Standby mode (which fits "when minimized" constraint)
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            } else {
                alarmManager.set(
                    AlarmManager.RTC_WAKEUP,
                    triggerTimeMs,
                    pendingIntent
                )
            }
        } catch (e: Exception) {
            Log.e("TaskAlarmScheduler", "Failed to schedule alarm", e)
        }
    }

    fun cancelAlarm(context: Context, taskId: Int) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val intent = Intent(context, TaskAlarmReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            taskId,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
            Log.d("TaskAlarmScheduler", "Cancelled alarm for task ID $taskId")
        }
    }

    private fun calculateNextTriggerTime(task: Task): Long {
        val now = Calendar.getInstance()
        val target = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, task.startHour)
            set(Calendar.MINUTE, task.startMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // If target is before now, move to tomorrow
        if (target.before(now)) {
            target.add(Calendar.DAY_OF_YEAR, 1)
        }

        when (task.repeatType.uppercase()) {
            "ONCE", "DAILY" -> {
                // Target is already set properly (today or tomorrow)
            }
            "WEEKDAYS" -> {
                // Skip Saturday & Sunday
                while (target.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY || 
                       target.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                    target.add(Calendar.DAY_OF_YEAR, 1)
                }
            }
            "CUSTOM" -> {
                // If specific repeatDays is set (e.g. "1,2,3..."), find next match.
                // 1=Monday (matching Calendar fields, but Calendar has Sunday=1. 
                // Let's standardise repeatDays: "1"=Monday, "2"=Tuesday, ..., "7"=Sunday.
                val preferredDays = task.repeatDays.split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .toSet()

                if (preferredDays.isNotEmpty()) {
                    var limit = 14 // Safety limit to avoid infinite loops
                    while (limit > 0) {
                        val calendarDay = target.get(Calendar.DAY_OF_WEEK)
                        // Map Calendar.DAY_OF_WEEK (Sun=1, Mon=2... Sat=7) to Custom (Mon=1 ... Sun=7)
                        val mappedDay = when (calendarDay) {
                            Calendar.SUNDAY -> 7
                            Calendar.MONDAY -> 1
                            Calendar.TUESDAY -> 2
                            Calendar.WEDNESDAY -> 3
                            Calendar.THURSDAY -> 4
                            Calendar.FRIDAY -> 5
                            Calendar.SATURDAY -> 6
                            else -> 1
                        }
                        if (preferredDays.contains(mappedDay)) {
                            break
                        }
                        target.add(Calendar.DAY_OF_YEAR, 1)
                        limit--
                    }
                }
            }
        }
        return target.timeInMillis
    }
}
