package com.example.data

import android.util.Log
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskRepository(
    private val taskDao: TaskDao,
    private val settingsDao: CompanionSettingsDao
) {
    val allTasksFlow: Flow<List<Task>> = taskDao.getAllTasksFlow()
    val companionSettingsFlow: Flow<CompanionSettings?> = settingsDao.getSettingsFlow()

    suspend fun getTaskById(id: Int): Task? = taskDao.getTaskById(id)

    suspend fun insertTask(task: Task): Long = taskDao.insertTask(task)

    suspend fun updateTask(task: Task) = taskDao.updateTask(task)

    suspend fun deleteTask(task: Task) = taskDao.deleteTask(task)

    suspend fun deleteTaskById(id: Int) = taskDao.deleteTaskById(id)

    suspend fun getSettings(): CompanionSettings {
        var settings = settingsDao.getSettings()
        if (settings == null) {
            settings = CompanionSettings()
            settingsDao.insertOrUpdateSettings(settings)
        }
        return settings
    }

    suspend fun updateSettings(settings: CompanionSettings) {
        settingsDao.insertOrUpdateSettings(settings)
    }

    // Custom flow to check day change streaks & reset completed tasks
    suspend fun checkDailyTransitions() {
        val todayStr = getTodayDateString()
        var settings = getSettings()

        // 1. Check if we need to advance the streak or if we missed a day
        if (settings.lastActiveDateString.isNotEmpty()) {
            if (settings.lastActiveDateString != todayStr) {
                // Check if lastActiveDate is yesterday to preserve streak
                val isYesterday = isYesterday(settings.lastActiveDateString)
                val newStreak = if (isYesterday) settings.streakCount else 0 // Missed a day -> reset to 0 (or keep if same day)
                
                settings = settings.copy(
                    lastActiveDateString = todayStr,
                    streakCount = newStreak
                )
                updateSettings(settings)
            }
        } else {
            // First time active
            settings = settings.copy(lastActiveDateString = todayStr, streakCount = 1)
            updateSettings(settings)
        }
    }

    suspend fun completeTask(task: Task) {
        val todayStr = getTodayDateString()
        
        // 1. Mark task as completed for today
        val updatedTask = task.copy(
            isCompleted = true,
            completedDateString = todayStr
        )
        taskDao.updateTask(updatedTask)

        // 2. Grant XP and level up if necessary
        var settings = getSettings()
        
        // Gain XP based on Priority
        val xpGain = when (task.priority.uppercase()) {
            "HIGH" -> 35
            "MEDIUM" -> 20
            else -> 10
        }

        var newXp = settings.xp + xpGain
        var newLevel = settings.level
        var nextLevelXp = newLevel * 100

        while (newXp >= nextLevelXp) {
            newXp -= nextLevelXp
            newLevel++
            nextLevelXp = newLevel * 100
        }

        // Streak check: if completed last task today and didn't complete anything yesterday, we increment/maintain streak
        var newStreak = settings.streakCount
        if (settings.lastCompletedDateString != todayStr) {
            if (settings.lastCompletedDateString.isEmpty()) {
                newStreak = 1
            } else if (settings.lastCompletedDateString == todayStr) {
                // Already did action today
            } else if (isYesterday(settings.lastCompletedDateString)) {
                newStreak += 1
            } else {
                newStreak = 1 // Reset since we missed a day
            }
        }

        settings = settings.copy(
            xp = newXp,
            level = newLevel,
            lastCompletedDateString = todayStr,
            streakCount = newStreak,
            lastActiveDateString = todayStr
        )
        updateSettings(settings)
    }

    suspend fun uncompleteTask(task: Task) {
        // Mark task as incomplete for today
        val updatedTask = task.copy(
            isCompleted = false,
            completedDateString = ""
        )
        taskDao.updateTask(updatedTask)

        // Loose small amount of XP (penalty is friendly, e.g. -5 XP, won't de-level)
        val settings = getSettings()
        val newXp = maxOf(0, settings.xp - 10)
        updateSettings(settings.copy(xp = newXp))
    }

    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Calendar.getInstance().time)
    }

    private fun isYesterday(dateStr: String): Boolean {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
            val date = sdf.parse(dateStr) ?: return false
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            val yesterdayStr = sdf.format(cal.time)
            return dateStr == yesterdayStr
        } catch (e: Exception) {
            Log.e("TaskRepository", "Error parsing date string", e)
        }
        return false
    }
}
