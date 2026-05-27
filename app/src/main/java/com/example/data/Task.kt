package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val category: String, // study, workout, break, meal, sleep, custom
    val startHour: Int,
    val startMinute: Int,
    val endHour: Int = 0,
    val endMinute: Int = 0,
    val hasEndTime: Boolean = false,
    val repeatType: String, // ONCE, DAILY, WEEKDAYS, CUSTOM
    val repeatDays: String, // Comma separated days "1,2,3,4,5" (1=Monday, 7=Sunday)
    val priority: String, // LOW, MEDIUM, HIGH
    val note: String = "",
    val isCompleted: Boolean = false,
    val completedDateString: String = "" // "YYYY-MM-DD" of when it was last completed
) {
    fun getFormattedTime(): String {
        val startStr = String.format("%02d:%02d", startHour, startMinute)
        if (!hasEndTime) return startStr
        val endStr = String.format("%02d:%02d", endHour, endMinute)
        return "$startStr - $endStr"
    }
}
