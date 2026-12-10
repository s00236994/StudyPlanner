package com.example.studyplanner.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyplanner.data.Assignment
import com.example.studyplanner.data.StudyPlannerRepository
import com.example.studyplanner.ui.module.ModulesUiState
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

// ViewModel for the Dashboard and Assignments screens
// Turns Room Flows into StateFlows that Compose can collect
class HomeViewModel(studyPlannerRepository: StudyPlannerRepository) : ViewModel() {

    val homeUiState: StateFlow<HomeUiState> =
        studyPlannerRepository.getAllAssignmentsStream().map { HomeUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = HomeUiState()
            )

    val modulesUiState: StateFlow<ModulesUiState> =
        studyPlannerRepository.getAllModulesStream().map { ModulesUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ModulesUiState()
            )

    val focusMinutes: StateFlow<Int> =
        studyPlannerRepository.getFocusMinutesSinceStream(System.currentTimeMillis() - ONE_WEEK_MILLIS)
            .map { it ?: 0 }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = 0
            )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
        private const val ONE_WEEK_MILLIS = 7 * 86_400_000L
    }
}

data class HomeUiState(val assignmentList: List<Assignment> = listOf())