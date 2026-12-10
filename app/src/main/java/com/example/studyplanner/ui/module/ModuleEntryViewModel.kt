package com.example.studyplanner.ui.module

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.studyplanner.data.Module
import com.example.studyplanner.data.StudyPlannerRepository

class ModuleEntryViewModel(private val studyPlannerRepository: StudyPlannerRepository) :
    ViewModel() {

    var moduleUiState by mutableStateOf(ModuleUiState())
        private set

    fun updateUiState(moduleDetails: ModuleDetails) {
        moduleUiState = ModuleUiState(
            moduleDetails = moduleDetails,
            isEntryValid = validateInput(moduleDetails)
        )
    }

    suspend fun saveModule() {
        if (validateInput()) {
            studyPlannerRepository.insertModule(moduleUiState.moduleDetails.toModule())
        }
    }

    private fun validateInput(uiState: ModuleDetails = moduleUiState.moduleDetails): Boolean {
        return with(uiState) {
            code.isNotBlank() && name.isNotBlank()
        }
    }
}

data class ModuleUiState(
    val moduleDetails: ModuleDetails = ModuleDetails(),
    val isEntryValid: Boolean = false
)

data class ModuleDetails(
    val id: Int = 0,
    val code: String = "",
    val name: String = ""
)

fun ModuleDetails.toModule(): Module = Module(
    id = id,
    code = code,
    name = name
)

fun Module.toModuleDetails(): ModuleDetails = ModuleDetails(
    id = id,
    code = code,
    name = name
)