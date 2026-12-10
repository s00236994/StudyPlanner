package com.example.studyplanner.ui.assignment

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyplanner.data.Assignment
import com.example.studyplanner.data.ReminderRepository
import com.example.studyplanner.data.StudyPlannerRepository
import com.example.studyplanner.ui.module.ModulesUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// ViewModel for the Add Assignment screen. Holds the form values, checks them,
// saves the assignment to Room and starts a WorkManager reminder
class AssignmentEntryViewModel(
    private val studyPlannerRepository: StudyPlannerRepository,
    private val reminderRepository: ReminderRepository
) : ViewModel() {

    var assignmentUiState by mutableStateOf(AssignmentUiState())
        private set

    val modulesUiState: StateFlow<ModulesUiState> =
        studyPlannerRepository.getAllModulesStream().map { ModulesUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ModulesUiState()
            )

    fun updateUiState(assignmentDetails: AssignmentDetails) {
        assignmentUiState = AssignmentUiState(
            assignmentDetails = assignmentDetails,
            isEntryValid = validateInput(assignmentDetails)
        )
    }

    suspend fun saveAssignment() {
        if (validateInput()) {
            studyPlannerRepository.insertAssignment(assignmentUiState.assignmentDetails.toAssignment())
            reminderRepository.scheduleReminder(assignmentUiState.assignmentDetails.title)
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

data class AssignmentUiState(
    val assignmentDetails: AssignmentDetails = AssignmentDetails(),
    val isEntryValid: Boolean = false
)

data class AssignmentDetails(
    val id: Int = 0,
    val moduleId: Int = 0,
    val title: String = "",
    val dueDate: Long = 0L,
    val priority: String = "Medium",
    val status: String = "To do",
    val notes: String = "",
    val photoPath: String? = null
)

fun AssignmentDetails.toAssignment(): Assignment = Assignment(
    id = id,
    moduleId = moduleId,
    title = title,
    dueDate = dueDate,
    priority = priority,
    status = status,
    notes = notes,
    photoPath = photoPath
)

fun Assignment.toAssignmentDetails(): AssignmentDetails = AssignmentDetails(
    id = id,
    moduleId = moduleId,
    title = title,
    dueDate = dueDate,
    priority = priority,
    status = status,
    notes = notes,
    photoPath = photoPath
)