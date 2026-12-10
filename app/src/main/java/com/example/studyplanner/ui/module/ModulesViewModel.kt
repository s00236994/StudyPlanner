package com.example.studyplanner.ui.module

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyplanner.data.Module
import com.example.studyplanner.data.StudyPlannerRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
class ModulesViewModel(studyPlannerRepository: StudyPlannerRepository) : ViewModel() {

    val modulesUiState: StateFlow<ModulesUiState> =
        studyPlannerRepository.getAllModulesStream().map { ModulesUiState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ModulesUiState()
            )

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

data class ModulesUiState(val moduleList: List<Module> = listOf())