package com.example.studyplanner.ui.assignment

import android.graphics.Bitmap
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyplanner.data.StudyPlannerRepository
import com.example.studyplanner.data.StudySession
import com.example.studyplanner.ui.module.ModulesUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AssignmentDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val studyPlannerRepository: StudyPlannerRepository
) : ViewModel() {

    private val assignmentId: Int = checkNotNull(savedStateHandle[ASSIGNMENT_ID_ARG])

    var photo by mutableStateOf<Bitmap?>(null)
        private set

    fun updatePhoto(bitmap: Bitmap) {
        photo = bitmap
    }

    val uiState: StateFlow<AssignmentDetailsUiState> =
        studyPlannerRepository.getAssignmentStream(assignmentId)
            .filterNotNull()
            .map { AssignmentDetailsUiState(assignmentDetails = it.toAssignmentDetails()) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = AssignmentDetailsUiState()
            )

    val modulesUiState: StateFlow<ModulesUiState> =
        studyPlannerRepository.getAllModulesStream().map { ModulesUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ModulesUiState()
            )

    val studySessions: StateFlow<List<StudySession>> =
        studyPlannerRepository.getStudySessionsForAssignmentStream(assignmentId)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = listOf()
            )

    fun markAsDone() {
        viewModelScope.launch {
            val currentAssignment = uiState.value.assignmentDetails.toAssignment()
            studyPlannerRepository.updateAssignment(currentAssignment.copy(status = "Done"))
        }
    }

    suspend fun deleteAssignment() {
        studyPlannerRepository.deleteAssignment(uiState.value.assignmentDetails.toAssignment())
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
        const val ASSIGNMENT_ID_ARG = "assignmentId"
    }
}

data class AssignmentDetailsUiState(
    val assignmentDetails: AssignmentDetails = AssignmentDetails()
)