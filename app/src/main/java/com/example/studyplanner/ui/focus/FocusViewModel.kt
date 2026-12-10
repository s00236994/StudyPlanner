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

    suspend fun saveSession() {
        val minutesStudied = (FOCUS_SECONDS - _uiState.value.secondsLeft) / 60
        if (minutesStudied > 0) {
            studyPlannerRepository.insertStudySession(
                StudySession(
                    assignmentId = assignmentId,
                    startTime = startTime,
                    durationMinutes = minutesStudied,
                    distractions = _uiState.value.distractions,
                    averageLux = 0f
                )
            )
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
        private const val FOCUS_SECONDS = 25 * 60
    }
}