package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface CompanionSettingsDao {
    @Query("SELECT * FROM companion_settings WHERE id = 1 LIMIT 1")
    fun getSettingsFlow(): Flow<CompanionSettings?>

    @Query("SELECT * FROM companion_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): CompanionSettings?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateSettings(settings: CompanionSettings)
}
