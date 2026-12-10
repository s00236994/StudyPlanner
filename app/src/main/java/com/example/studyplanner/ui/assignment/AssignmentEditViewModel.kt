package com.example.studyplanner.ui.assignment

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyplanner.data.StudyPlannerRepository
import com.example.studyplanner.ui.module.ModulesUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AssignmentEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val studyPlannerRepository: StudyPlannerRepository
) : ViewModel() {

    var assignmentUiState by mutableStateOf(AssignmentUiState())
        private set

    private val assignmentId: Int =
        checkNotNull(savedStateHandle[AssignmentDetailsViewModel.ASSIGNMENT_ID_ARG])

    val modulesUiState: StateFlow<ModulesUiState> =
        studyPlannerRepository.getAllModulesStream().map { ModulesUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ModulesUiState()
            )

    init {
        viewModelScope.launch {
            assignmentUiState = AssignmentUiState(
                assignmentDetails = studyPlannerRepository.getAssignmentStream(assignmentId)
                    .filterNotNull()
                    .first()
                    .toAssignmentDetails(),
                isEntryValid = true
            )
        }
    }

    fun updateUiState(assignmentDetails: AssignmentDetails) {
        assignmentUiState = AssignmentUiState(
            assignmentDetails = assignmentDetails,
            isEntryValid = validateInput(assignmentDetails)
        )
    }

    suspend fun updateAssignment() {
        if (validateInput()) {
            studyPlannerRepository.updateAssignment(assignmentUiState.assignmentDetails.toAssignment())
        }
    }

    private fun validateInput(uiState: AssignmentDetails = assignmentUiState.assignmentDetails): Boolean {
        return with(uiState) {
            title.isNotBlank() && moduleId != 0 && dueDate != 0L
        }
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}