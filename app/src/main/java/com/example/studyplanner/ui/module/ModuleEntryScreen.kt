package com.example.studyplanner.ui.module

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyplanner.R
import com.example.studyplanner.ui.AppViewModelProvider
import com.example.studyplanner.ui.theme.StudyPlannerTheme
import kotlinx.coroutines.launch

@Composable
fun ModuleEntryScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ModuleEntryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    ModuleEntryBody(
        moduleUiState = viewModel.moduleUiState,
        onModuleValueChange = viewModel::updateUiState,
        onSaveClick = {
            coroutineScope.launch {
                viewModel.saveModule()
                navigateBack()
            }
        },
        modifier = modifier
    )
}

@Composable
fun ModuleEntryBody(
    moduleUiState: ModuleUiState,
    onModuleValueChange: (ModuleDetails) -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = moduleUiState.moduleDetails.code,
            onValueChange = { onModuleValueChange(moduleUiState.moduleDetails.copy(code = it)) },
            label = { Text(stringResource(R.string.module_code)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = moduleUiState.moduleDetails.name,
            onValueChange = { onModuleValueChange(moduleUiState.moduleDetails.copy(name = it)) },
            label = { Text(stringResource(R.string.module_name)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = onSaveClick,
            enabled = moduleUiState.isEntryValid,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.save))
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ModuleEntryBodyPreview() {
    StudyPlannerTheme {
        ModuleEntryBody(
            moduleUiState = ModuleUiState(
                ModuleDetails(code = "MAD", name = "Mobile Application Development"),
                isEntryValid = true
            ),
            onModuleValueChange = {},
            onSaveClick = {}
        )
    }
}