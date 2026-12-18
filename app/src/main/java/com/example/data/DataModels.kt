package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Entity(tableName = "player_profile")
data class PlayerProfile(
    @PrimaryKey val id: Int = 1,
    val displayName: String = "PLAYER",
    val bestEndlessScore: Long = 0L,
    val bestEndlessDistance: Long = 0L,
    val totalDeaths: Long = 0L,
    val totalRuns: Long = 0L,
    val highestUnlockedStage: Long = 1L,
    val soundEnabled: Boolean = true
)

@Entity(tableName = "endless_runs")
data class EndlessRunRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val score: Long = 0L,
    val distanceMeters: Long = 0L,
    val trapsCleared: Long = 0L,
    val durationSeconds: Long = 0L,
    val causeOfDeath: String = "Abyss",
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "stage_progress")
data class StageProgress(
    @PrimaryKey val stageNumber: Long = 1L,
    val completed: Boolean = false,
    val deaths: Long = 0L,
    val bestTimeMs: Long = 0L
)
