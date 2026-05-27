package com.example.receiver

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.data.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class TaskAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val taskId = intent.getIntExtra("TASK_ID", -1)
        val taskTitle = intent.getStringExtra("TASK_TITLE") ?: "Task Event"
        val taskCategory = intent.getStringExtra("TASK_CATEGORY") ?: "custom"
        
        if (taskId == -1) return

        // Fetch companion details to construct personalized notification text
        val database = AppDatabase.getDatabase(context)
        val settingsDao = database.companionSettingsDao()
        val taskDao = database.taskDao()

        CoroutineScope(Dispatchers.IO).launch {
            val settings = settingsDao.getSettings()
            val task = taskDao.getTaskById(taskId)
            
            // Check if task is already completed today. If completed today, do not notify!
            val todayStr = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Calendar.getInstance().time)
            if (task != null && task.isCompleted && task.completedDateString == todayStr) {
                return@launch
            }

            // Create motivational wording
            val name = settings?.username ?: "Senpai"
            val companionGender = settings?.gender ?: "GIRL"
            
            val message = getMotivationalMessage(taskCategory, name, companionGender)

            showNotification(context, taskId, taskTitle, message)
            
            // Schedule the next occurrence if repeating
            if (task != null && task.repeatType != "ONCE") {
                TaskAlarmScheduler.scheduleAlarm(context, task)
            }
        }
    }

    private fun showNotification(context: Context, taskId: Int, title: String, message: String) {
        val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channelId = "ani_schedule_notifications"

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "AniSchedule Reminders",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Chibi Companion Scheduling Reminders"
            }
            notificationManager.createNotificationChannel(channel)
        }

        val tapIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            putExtra("OPEN_TASK_ID", taskId)
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            taskId,
            tapIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm) // System resource fallback which is guaranteed to exist
            .setContentTitle("⏰ $title")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(taskId, notification)
    }

    private fun getMotivationalMessage(category: String, username: String, gender: String): String {
        val suffix = if (gender == "GIRL") "🌸" else "✨"
        return when (category.lowercase()) {
            "study" -> {
                val phrases = listOf(
                    "Time to study, $username! Let's power through this together! $suffix",
                    "A brand new study session begins! Let's focus and level up our brain! 📚$suffix",
                    "Concentrate, $username! Your future self will thank you! Let's do it! 🌟"
                )
                phrases.random()
            }
            "workout" -> {
                val phrases = listOf(
                    "Workout time! Get ready to sweat, $username! Flex those chibi muscles! 💪$suffix",
                    "Come on, let's stretch and exercise! Stay energized and healthy! 🏃‍♂️$suffix",
                    "No pain, no gain! Let's push forward together, $username! 🏅"
                )
                phrases.random()
            }
            "break" -> {
                val phrases = listOf(
                    "Phew, time for a break! Let's grab a warm drink, $username! ☕$suffix",
                    "Break time! Rest those eyes, stretch a bit, and relax! You've done well! 🧸$suffix",
                    "Take a deep breath and unwind. You're doing incredible! 🍃"
                )
                phrases.random()
            }
            "meal" -> {
                val phrases = listOf(
                    "It's meal time! Don't forget to eat delicious food, $username! 🍱$suffix",
                    "Yum, food time! Nutrition is important for our productivity! Eat up! 🍙$suffix",
                    "Time for a yummy bite! Bon appétit, $username! 🍰"
                )
                phrases.random()
            }
            "sleep" -> {
                val phrases = listOf(
                    "Goodnight, $username... Let's get deep sleep and recharge well! 🌙$suffix",
                    "Yaaaaawwn... Sleep time! Let's offline together. Sweet dreams! 💤$suffix",
                    "Time to tuck in! Sweet chibi dreams, $username! Rest well! 🌟"
                )
                phrases.random()
            }
            else -> {
                val phrases = listOf(
                    "Hey $username! This task is starting! Let's check it off with style! 🎯$suffix",
                    "Next adventure starts now! Ready to do high-quality work? Let's go! 🚀$suffix",
                    "Your companion is cheering for you! Let's win this task, $username! 🥳"
                )
                phrases.random()
            }
        }
    }
}
