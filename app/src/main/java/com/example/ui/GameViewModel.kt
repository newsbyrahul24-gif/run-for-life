package com.example.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.RetroSoundEngine
import com.example.data.EndlessRunRecord
import com.example.data.GameRepository
import com.example.data.PlayerProfile
import com.example.data.StageProgress
import com.example.data.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GameViewModel(
    private val repository: GameRepository,
    appContext: Context? = null
) : ViewModel() {

    val soundEngine = RetroSoundEngine(context = appContext)

    private val _mutationError = MutableStateFlow<String?>(null)
    val mutationError: StateFlow<String?> = _mutationError.asStateFlow()

    val profileState: StateFlow<UiState<PlayerProfile?>> = repository.observeProfile()
        .onEach { profile ->
            if (profile != null) {
                soundEngine.enabled = profile.soundEnabled
            }
        }
        .map<PlayerProfile?, UiState<PlayerProfile?>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(error.message ?: "Failed to load runner profile"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val stagesState: StateFlow<UiState<List<StageProgress>>> = repository.observeStageProgress()
        .map<List<StageProgress>, UiState<List<StageProgress>>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(error.message ?: "Failed to load stage progress"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val recentRunsState: StateFlow<UiState<List<EndlessRunRecord>>> = repository.observeRecentRuns()
        .map<List<EndlessRunRecord>, UiState<List<EndlessRunRecord>>> { UiState.Success(it) }
        .catch { error ->
            emit(UiState.Error(error.message ?: "Failed to load run history"))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    init {
        viewModelScope.launch {
            repository.ensureProfileExists()
        }
    }

    fun recordEndlessRun(
        score: Int,
        distanceMeters: Int,
        trapsCleared: Int,
        durationSeconds: Int,
        causeOfDeath: String
    ) {
        viewModelScope.launch {
            repository.recordEndlessRun(
                score = score,
                distanceMeters = distanceMeters,
                trapsCleared = trapsCleared,
                durationSeconds = durationSeconds,
                causeOfDeath = causeOfDeath
            )
        }
    }

    fun recordStageOutcome(stageNumber: Int, cleared: Boolean, clearTimeMs: Long) {
        viewModelScope.launch {
            repository.recordStageAttempt(
                stageNumber = stageNumber,
                cleared = cleared,
                clearTimeMs = clearTimeMs
            )
        }
    }

    fun unlockStageViaAd(stageNumber: Int) {
        viewModelScope.launch {
            repository.unlockStageViaAd(stageNumber)
            soundEngine.playStageClear()
        }
    }

    fun toggleSound(currentlyEnabled: Boolean) {
        val next = !currentlyEnabled
        soundEngine.enabled = next
        if (next) {
            soundEngine.playMilestone()
        }
        viewModelScope.launch {
            repository.setSoundEnabled(next)
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            repository.updateDisplayName(name)
        }
    }

    fun dismissError() {
        _mutationError.value = null
    }

    override fun onCleared() {
        soundEngine.release()
        super.onCleared()
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
