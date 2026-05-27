package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.CompanionSettings
import com.example.data.Task
import com.example.data.TaskRepository
import com.example.receiver.TaskAlarmScheduler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository
    
    val allTasks: StateFlow<List<Task>>
    val settings: StateFlow<CompanionSettings>

    // Dynamic Chibi Companion States
    private val _companionExpression = MutableStateFlow("happy")
    val companionExpression: StateFlow<String> = _companionExpression.asStateFlow()

    private val _companionSpeech = MutableStateFlow("Welcome back, Senpai! Ready for a productive day? 🌸")
    val companionSpeech: StateFlow<String> = _companionSpeech.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        repository = TaskRepository(database.taskDao(), database.companionSettingsDao())
        
        allTasks = repository.allTasksFlow.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

        // Load or create settings
        viewModelScope.launch {
            repository.checkDailyTransitions()
            val initialSettings = repository.getSettings()
            _settings.value = initialSettings
            
            // Adjust speech based on levels & greeting
            updateGreetingSpeech(initialSettings.username)
        }

        settings = repository.companionSettingsFlow
            .map { it ?: CompanionSettings() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = CompanionSettings()
            )
    }

    private val _settings = MutableStateFlow(CompanionSettings())

    fun updateCompanionExpression(expression: String) {
        _companionExpression.value = expression
    }

    fun updateCompanionSpeech(speech: String) {
        _companionSpeech.value = speech
    }

    // React to various scheduling states
    fun triggerReaction(type: String, taskTitle: String = "") {
        viewModelScope.launch {
            val username = settings.value.username
            val genderSuffix = if (settings.value.gender == "GIRL") "🌸" else "✨"
            when (type) {
                "COMPLETED" -> {
                    _companionExpression.value = "excited"
                    _companionSpeech.value = listOf(
                        "Woohoo! You completed '$taskTitle'! Proud of you, $username! 🎉",
                        "Incredible work! We gained neat XP points! Keep going! $genderSuffix",
                        "Perfect! Our scheduling power is rising! You're amazing! ⭐"
                    ).random()
                    
                    // Stay excited for 5 seconds, then return to normal
                    delay(5000)
                    evaluateScheduleStatus()
                }
                "UNCOMPLETED" -> {
                    _companionExpression.value = "worried"
                    _companionSpeech.value = "Did you make a mistake? It's fine to retry, $username! Let's get it next time! 🧸"
                    delay(4000)
                    evaluateScheduleStatus()
                }
                "MISSED" -> {
                    _companionExpression.value = "worried"
                    _companionSpeech.value = "Oh no, we missed '$taskTitle'... Don't sweat it, $username! Let's tackle the next one! 💪"
                }
                "IDLE" -> {
                    _companionExpression.value = "sleepy"
                    _companionSpeech.value = "Mmm... it's been quiet. Are we relaxing, $username? Yaaawwwun... 💤"
                }
                "IDLE_TAP" -> {
                    // Tap reaction
                    val previousExpression = _companionExpression.value
                    val previousSpeech = _companionSpeech.value
                    _companionExpression.value = "cheering"
                    _companionSpeech.value = listOf(
                        "Kyaaa! That tickles, $username! I'm cheering for your schedule! 💖",
                        "Yes! Let's show today who's boss! High five! ✋$genderSuffix",
                        "Your companion is always here to inspire you, $username! Let's do our best!"
                    ).random()
                    delay(4000)
                    _companionExpression.value = previousExpression
                    _companionSpeech.value = previousSpeech
                }
            }
        }
    }

    // Auto update speech based on current schedule
    fun evaluateScheduleStatus() {
        viewModelScope.launch {
            val now = Calendar.getInstance()
            val currentHour = now.get(Calendar.HOUR_OF_DAY)
            val currentMinute = now.get(Calendar.MINUTE)
            val tasksList = allTasks.value
            val todayStr = getTodayDateString()

            // Filter tasks today (since repeating completedDateString matches todayStr)
            val ongoing = tasksList.find { task ->
                val startTotal = task.startHour * 60 + task.startMinute
                val endTotal = if (task.hasEndTime) task.endHour * 60 + task.endMinute else startTotal + 60
                val nowTotal = currentHour * 60 + currentMinute
                nowTotal in startTotal until endTotal && (!task.isCompleted || task.completedDateString != todayStr)
            }

            if (ongoing != null) {
                _companionExpression.value = "cheering"
                _companionSpeech.value = "We have an ongoing task: '${ongoing.title}'! Let's concentrate, ${settings.value.username}! 🎯"
                return@launch
            }

            // Find upcoming task
            val upcoming = tasksList.filter { task ->
                val startTotal = task.startHour * 60 + task.startMinute
                val nowTotal = currentHour * 60 + currentMinute
                startTotal > nowTotal && (!task.isCompleted || task.completedDateString != todayStr)
            }.minByOrNull { it.startHour * 60 + it.startMinute }

            if (upcoming != null) {
                _companionExpression.value = "happy"
                _companionSpeech.value = "Next up: '${upcoming.title}' at ${upcoming.getFormattedTime()}. You got this! ⏰"
                return@launch
            }

            // Fallback: Sleepy or happy
            if (currentHour >= 22 || currentHour < 6) {
                _companionExpression.value = "sleepy"
                _companionSpeech.value = "Yawn... Aren't you tired, ${settings.value.username}? We should sleep soon! 🌙💤"
            } else {
                _companionExpression.value = "happy"
                val genderSuffix = if (settings.value.gender == "GIRL") "🌸" else "✨"
                _companionSpeech.value = "Freedom! No urgent tasks scheduled right now. Let's plan some more! $genderSuffix"
            }
        }
    }

    private fun updateGreetingSpeech(username: String) {
        val cal = Calendar.getInstance()
        val hour = cal.get(Calendar.HOUR_OF_DAY)
        val greeting = when {
            hour in 5..11 -> "Good morning, $username! Did you sleep well? 🌅"
            hour in 12..17 -> "Good afternoon, $username! Let's conquer the day! ☕"
            else -> "Good evening, $username! Ready to review our progress? 🌌"
        }
        _companionSpeech.value = greeting
    }

    // Repository bindings
    fun insertTask(task: Task, context: Context) {
        viewModelScope.launch {
            val id = repository.insertTask(task)
            val fullTask = task.copy(id = id.toInt())
            TaskAlarmScheduler.scheduleAlarm(context, fullTask)
            evaluateScheduleStatus()
        }
    }

    fun updateTask(task: Task, context: Context) {
        viewModelScope.launch {
            repository.updateTask(task)
            TaskAlarmScheduler.cancelAlarm(context, task.id)
            TaskAlarmScheduler.scheduleAlarm(context, task)
            evaluateScheduleStatus()
        }
    }

    fun deleteTask(task: Task, context: Context) {
        viewModelScope.launch {
            repository.deleteTask(task)
            TaskAlarmScheduler.cancelAlarm(context, task.id)
            evaluateScheduleStatus()
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            val todayStr = getTodayDateString()
            val isCompletedToday = task.isCompleted && task.completedDateString == todayStr

            if (isCompletedToday) {
                repository.uncompleteTask(task)
                triggerReaction("UNCOMPLETED", task.title)
            } else {
                repository.completeTask(task)
                triggerReaction("COMPLETED", task.title)
            }
        }
    }

    fun saveSettings(newSettings: CompanionSettings) {
        viewModelScope.launch {
            repository.updateSettings(newSettings)
            evaluateScheduleStatus()
        }
    }

    private fun getTodayDateString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        return sdf.format(Calendar.getInstance().time)
    }
}
