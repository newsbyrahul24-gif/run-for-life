package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GameDao {
    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    fun observeProfile(): Flow<PlayerProfile?>

    @Query("SELECT * FROM player_profile WHERE id = 1 LIMIT 1")
    suspend fun getProfileOnce(): PlayerProfile?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: PlayerProfile)

    @Query("SELECT * FROM stage_progress ORDER BY stageNumber ASC")
    fun observeStageProgress(): Flow<List<StageProgress>>

    @Query("SELECT * FROM stage_progress WHERE stageNumber = :stageNumber LIMIT 1")
    suspend fun getStageOnce(stageNumber: Long): StageProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStage(stage: StageProgress)

    @Query("SELECT * FROM endless_runs ORDER BY score DESC, createdAtMs DESC LIMIT 15")
    fun observeTopRuns(): Flow<List<EndlessRunRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRun(run: EndlessRunRecord)
}
