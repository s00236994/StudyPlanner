package com.example.studyplanner.ui.assignment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.studyplanner.R
import com.example.studyplanner.data.Datasource
import com.example.studyplanner.data.Module
import com.example.studyplanner.ui.AppViewModelProvider
import com.example.studyplanner.ui.theme.StudyPlannerTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

@Composable
fun AssignmentEntryScreen(
    navigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AssignmentEntryViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    val modulesUiState by viewModel.modulesUiState.collectAsState()

    AssignmentEntryBody(
        assignmentUiState = viewModel.assignmentUiState,
        modules = modulesUiState.moduleList,
        onAssignmentValueChange = viewModel::updateUiState,
        onSaveClick = {
            coroutineScope.launch {
                viewModel.saveAssignment()
                navigateBack()
            }
        },
        onCancelClick = navigateBack,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AssignmentEntryBody(
    assignmentUiState: AssignmentUiState,
    modules: List<Module>,
    onAssignmentValueChange: (AssignmentDetails) -> Unit,
    onSaveClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val details = assignmentUiState.assignmentDetails
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = details.title,
            onValueChange = { onAssignmentValueChange(details.copy(title = it)) },
            label = { Text(stringResource(R.string.title)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.module),
            style = MaterialTheme.typography.titleMedium
        )
        modules.forEach { module ->
            Row(
                modifier = Modifier.selectable(
                    selected = details.moduleId == module.id,
                    onClick = { onAssignmentValueChange(details.copy(moduleId = module.id)) }
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = details.moduleId == module.id,
                    onClick = { onAssignmentValueChange(details.copy(moduleId = module.id)) }
                )
                Text(text = module.code)
            }
        }

        Text(
            text = stringResource(R.string.priority),
            style = MaterialTheme.typography.titleMedium
        )
        listOf("High", "Medium", "Low").forEach { priority ->
            Row(
                modifier = Modifier.selectable(
                    selected = details.priority == priority,
                    onClick = { onAssignmentValueChange(details.copy(priority = priority)) }
                ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                RadioButton(
                    selected = details.priority == priority,
                    onClick = { onAssignmentValueChange(details.copy(priority = priority)) }
                )
                Text(text = priority)
            }
        }

        Text(
            text = stringResource(R.string.due_date),
            style = MaterialTheme.typography.titleMedium
        )
        OutlinedButton(
            onClick = { showDatePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = if (details.dueDate == 0L) {
                    stringResource(R.string.pick_due_date)
                } else {
                    SimpleDateFormat("E d MMM yyyy", Locale.getDefault()).format(details.dueDate)
                }
            )
        }

        OutlinedTextField(
            value = details.notes,
            onValueChange = { onAssignmentValueChange(details.copy(notes = it)) },
            label = { Text(stringResource(R.string.notes_optional)) },
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onCancelClick,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(R.string.cancel))
            }
            Button(
                onClick = onSaveClick,
                enabled = assignmentUiState.isEntryValid,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(R.string.save))
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = if (details.dueDate == 0L) null else details.dueDate
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            onAssignmentValueChange(details.copy(dueDate = it))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(text = stringResource(R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(text = stringResource(R.string.cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AssignmentEntryBodyPreview() {
    StudyPlannerTheme {
        AssignmentEntryBody(
            assignmentUiState = AssignmentUiState(
                AssignmentDetails(title = "Lab 5", moduleId = 1, priority = "High")
            ),
            modules = Datasource().loadModules(),
            onAssignmentValueChange = {},
            onSaveClick = {},
            onCancelClick = {}
        )
    }
}