package com.example.studyplanner.ui.focus

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyplanner.data.StudyPlannerRepository
import com.example.studyplanner.data.StudySession
import com.example.studyplanner.ui.assignment.AssignmentDetailsViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

// ViewModel for the Focus screen. Runs the 25 minute timer, reacts to the
// accelerometer and light sensor, and saves the finished session to Room
class FocusViewModel(
    savedStateHandle: SavedStateHandle,
    private val studyPlannerRepository: StudyPlannerRepository
) : ViewModel() {

    private val assignmentId: Int =
        checkNotNull(savedStateHandle[AssignmentDetailsViewModel.ASSIGNMENT_ID_ARG])

    private val _uiState = MutableStateFlow(FocusUiState())
    val uiState: StateFlow<FocusUiState> = _uiState.asStateFlow()

    val assignmentTitle: StateFlow<String> =
        studyPlannerRepository.getAssignmentStream(assignmentId)
            .map { it?.title ?: "" }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ""
            )

    private var startTime = 0L
    private var lightTotal = 0f
    private var lightReadings = 0

    fun startTimer() {
        if (_uiState.value.secondsLeft > 0) {
            if (startTime == 0L) {
                startTime = System.currentTimeMillis()
            }
            _uiState.update { it.copy(isRunning = true) }
        }
    }

    fun pauseTimer() {
        _uiState.update { it.copy(isRunning = false) }
    }

    fun tick() {
        _uiState.update { currentState ->
            if (!currentState.isRunning) {
                currentState
            } else if (currentState.secondsLeft <= 1) {
                currentState.copy(secondsLeft = 0, isRunning = false)
            } else {
                currentState.copy(secondsLeft = currentState.secondsLeft - 1)
            }
        }
    }

    fun onAccelerometerChanged(z: Float) {
        val faceDown = z < FACE_DOWN_LIMIT
        val currentState = _uiState.value

        if (faceDown == currentState.isFaceDown) {
            return
        }

        _uiState.update { it.copy(isFaceDown = faceDown) }

        if (faceDown) {
            startTimer()
        } else if (currentState.isRunning) {
            _uiState.update {
                it.copy(isRunning = false, distractions = it.distractions + 1)
            }
        }
    }

    fun onLightChanged(lux: Float) {
        if (_uiState.value.isRunning) {
            lightTotal += lux
            lightReadings++
        }
        _uiState.update {
            it.copy(lightLevel = lux.toInt(), showLightWarning = lux < DARK_LIMIT)
        }
    }

    suspend fun saveSession() {
        val minutesStudied = (FOCUS_SECONDS - _uiState.value.secondsLeft) / 60
        val averageLux = if (lightReadings > 0) lightTotal / lightReadings else 0f
        if (minutesStudied > 0) {
            studyPlannerRepository.insertStudySession(
                StudySession(
                    assignmentId = assignmentId,
                    startTime = startTime,
                    durationMinutes = minutesStudied,
                    distractions = _uiState.value.distractions,
                    averageLux = averageLux
                )
            )
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
        private const val FOCUS_SECONDS = 25 * 60
        private const val FACE_DOWN_LIMIT = -8f
        private const val DARK_LIMIT = 50f
    }
}