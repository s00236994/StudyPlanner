package com.example.studyplanner.ui.assignment

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyplanner.ui.AppViewModelProvider
import kotlinx.coroutines.launch

@Composable
fun AssignmentEditScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AssignmentEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val modulesUiState by viewModel.modulesUiState.collectAsState()

    AssignmentEntryBody(
        assignmentUiState = viewModel.assignmentUiState,
        modules = modulesUiState.moduleList,
        onAssignmentValueChange = viewModel::updateUiState,
        onSaveClick = {
            coroutineScope.launch {
                viewModel.updateAssignment()
                navigateBack()
            }
        },
        onCancelClick = navigateBack,
        modifier = modifier
    )
}