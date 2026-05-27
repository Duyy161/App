package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "companion_settings")
data class CompanionSettings(
    @PrimaryKey val id: Int = 1, // Only 1 settings record exists
    val username: String = "Senpai",
    val gender: String = "GIRL", // BOY, GIRL
    val chibiStyle: String = "CLASSIC", // CLASSIC, MODERN, CHIBI
    val hairColor: String = "#FFB6C1", // Pastel Pink default
    val outfitTheme: String = "UNIFORM", // UNIFORM, HOODIE, CASUAL, MAID_BUTLER
    val expressionPack: String = "DEFAULT",
    val xp: Int = 0,
    val level: Int = 1,
    val streakCount: Int = 0,
    val lastActiveDateString: String = "", // "YYYY-MM-DD" describing last active day
    val lastCompletedDateString: String = "" // "YYYY-MM-DD" describing last task completion
) {
    fun getXpProgress(): Float {
        val nextLevelXp = level * 100
        return if (nextLevelXp > 0) xp.toFloat() / nextLevelXp.toFloat() else 0f
    }
}
