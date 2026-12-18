package com.example.data

import com.example.game.StageDefinitions
import kotlinx.coroutines.flow.Flow

class GameRepository(private val dao: GameDao) {

    fun observeProfile(): Flow<PlayerProfile?> = dao.observeProfile()

    fun observeStageProgress(): Flow<List<StageProgress>> = dao.observeStageProgress()

    fun observeRecentRuns(): Flow<List<EndlessRunRecord>> = dao.observeTopRuns()

    suspend fun ensureProfileExists() {
        val existing = dao.getProfileOnce()
        if (existing == null) {
            dao.upsertProfile(PlayerProfile())
        } else if (existing.displayName.equals("Shadow Runner", ignoreCase = true)) {
            dao.upsertProfile(existing.copy(displayName = "PLAYER"))
        }
    }

    suspend fun recordEndlessRun(
        score: Int,
        distanceMeters: Int,
        trapsCleared: Int,
        durationSeconds: Int,
        causeOfDeath: String
    ) {
        val safeScore = score.coerceAtLeast(0).toLong()
        val safeDist = distanceMeters.coerceAtLeast(0).toLong()
        val safeTraps = trapsCleared.coerceAtLeast(0).toLong()
        val safeDur = durationSeconds.coerceAtLeast(0).toLong()
        val safeCause = causeOfDeath.trim().ifEmpty { "Abyss" }.take(50)

        dao.insertRun(
            EndlessRunRecord(
                score = safeScore,
                distanceMeters = safeDist,
                trapsCleared = safeTraps,
                durationSeconds = safeDur,
                causeOfDeath = safeCause
            )
        )

        val current = dao.getProfileOnce() ?: PlayerProfile()
        dao.upsertProfile(
            current.copy(
                bestEndlessScore = maxOf(current.bestEndlessScore, safeScore),
                bestEndlessDistance = maxOf(current.bestEndlessDistance, safeDist),
                totalDeaths = current.totalDeaths + 1L,
                totalRuns = current.totalRuns + 1L
            )
        )
    }

    suspend fun recordStageAttempt(
        stageNumber: Int,
        cleared: Boolean,
        clearTimeMs: Long
    ) {
        val boundedStage = stageNumber.coerceIn(1, StageDefinitions.TOTAL_STAGES).toLong()
        val existing = dao.getStageOnce(boundedStage)
        val safeTime = if (cleared) clearTimeMs.coerceAtLeast(1L) else 0L

        if (existing == null) {
            dao.upsertStage(
                StageProgress(
                    stageNumber = boundedStage,
                    completed = cleared,
                    deaths = if (cleared) 0L else 1L,
                    bestTimeMs = safeTime
                )
            )
        } else {
            val prevBest = existing.bestTimeMs
            val newBest = if (cleared) {
                if (prevBest == 0L) safeTime else minOf(prevBest, safeTime)
            } else {
                prevBest
            }
            dao.upsertStage(
                existing.copy(
                    completed = existing.completed || cleared,
                    deaths = if (cleared) existing.deaths else existing.deaths + 1L,
                    bestTimeMs = newBest
                )
            )
        }

        val current = dao.getProfileOnce() ?: PlayerProfile()
        val nextUnlocked = if (cleared) {
            maxOf(current.highestUnlockedStage, minOf(StageDefinitions.TOTAL_STAGES.toLong(), boundedStage + 1L))
        } else {
            current.highestUnlockedStage
        }
        dao.upsertProfile(
            current.copy(
                totalDeaths = if (cleared) current.totalDeaths else current.totalDeaths + 1L,
                highestUnlockedStage = nextUnlocked
            )
        )
    }

    suspend fun unlockStageViaAd(stageNumber: Int) {
        val target = stageNumber.coerceIn(1, StageDefinitions.TOTAL_STAGES).toLong()
        val current = dao.getProfileOnce() ?: PlayerProfile()
        if (target > current.highestUnlockedStage) {
            dao.upsertProfile(current.copy(highestUnlockedStage = target))
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        val current = dao.getProfileOnce() ?: PlayerProfile()
        dao.upsertProfile(current.copy(soundEnabled = enabled))
    }

    suspend fun updateDisplayName(name: String) {
        val cleaned = name.trim().ifEmpty { "PLAYER" }.take(16)
        val current = dao.getProfileOnce() ?: PlayerProfile()
        dao.upsertProfile(current.copy(displayName = cleaned))
    }
}
