package com.example.studyplanner.ui.module

import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyplanner.ui.AppViewModelProvider
import kotlinx.coroutines.launch

@Composable
fun ModuleEditScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ModuleEditViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    ModuleEntryBody(
        moduleUiState = viewModel.moduleUiState,
        onModuleValueChange = viewModel::updateUiState,
        onSaveClick = {
            coroutineScope.launch {
                viewModel.updateModule()
                navigateBack()
            }
        },
        modifier = modifier
    )
}