package com.example.studyplanner.ui.module

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.studyplanner.data.StudyPlannerRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ModuleEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val studyPlannerRepository: StudyPlannerRepository
) : ViewModel() {

    var moduleUiState by mutableStateOf(ModuleUiState())
        private set

    private val moduleId: Int = checkNotNull(savedStateHandle[MODULE_ID_ARG])

    init {
        viewModelScope.launch {
            moduleUiState = ModuleUiState(
                moduleDetails = studyPlannerRepository.getModuleStream(moduleId)
                    .filterNotNull()
                    .first()
                    .toModuleDetails(),
                isEntryValid = true
            )
        }
    }

    fun updateUiState(moduleDetails: ModuleDetails) {
        moduleUiState = ModuleUiState(
            moduleDetails = moduleDetails,
            isEntryValid = validateInput(moduleDetails)
        )
    }

    suspend fun updateModule() {
        if (validateInput()) {
            studyPlannerRepository.updateModule(moduleUiState.moduleDetails.toModule())
        }
    }

    private fun validateInput(uiState: ModuleDetails = moduleUiState.moduleDetails): Boolean {
        return with(uiState) {
            code.isNotBlank() && name.isNotBlank()
        }
    }

    companion object {
        const val MODULE_ID_ARG = "moduleId"
    }
}