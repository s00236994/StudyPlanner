package com.example.studyplanner.ui.module

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studyplanner.R
import com.example.studyplanner.data.Datasource
import com.example.studyplanner.data.Module
import com.example.studyplanner.ui.theme.StudyPlannerTheme

@Composable
fun ModulesScreen(
    modules: List<Module>,
    modifier: Modifier = Modifier,
    onAddModuleClick: () -> Unit = {},
    onEditModuleClick: (Module) -> Unit = {},
    onDeleteModuleClick: (Module) -> Unit = {}
) {
    var moduleToDelete by remember { mutableStateOf<Module?>(null) }

    Box(modifier = modifier) {
        if (modules.isEmpty()) {
            Text(
                text = stringResource(R.string.no_modules),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
            )
        } else {
            LazyColumn(modifier = Modifier.padding(horizontal = 8.dp)) {
                items(modules) { module ->
                    ModuleCard(
                        module = module,
                        onEditClick = { onEditModuleClick(module) },
                        onDeleteClick = { moduleToDelete = module },
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = onAddModuleClick,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.add_module)
            )
        }
    }

    moduleToDelete?.let { module ->
        DeleteModuleDialog(
            onDeleteConfirm = {
                moduleToDelete = null
                onDeleteModuleClick(module)
            },
            onDeleteCancel = { moduleToDelete = null }
        )
    }
}

@Composable
fun ModuleCard(
    module: Module,
    modifier: Modifier = Modifier,
    onEditClick: () -> Unit = {},
    onDeleteClick: () -> Unit = {}
) {
    Card(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = module.code,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = module.name,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            TextButton(onClick = onEditClick) {
                Text(text = stringResource(R.string.edit))
            }
            TextButton(onClick = onDeleteClick) {
                Text(text = stringResource(R.string.delete))
            }
        }
    }
}

@Composable
private fun DeleteModuleDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(stringResource(R.string.delete_module_question)) },
        modifier = modifier,
        dismissButton = {
            TextButton(onClick = onDeleteCancel) {
                Text(stringResource(R.string.no))
            }
        },
        confirmButton = {
            TextButton(onClick = onDeleteConfirm) {
                Text(stringResource(R.string.yes))
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
fun ModulesScreenPreview() {
    StudyPlannerTheme {
        ModulesScreen(
            modules = Datasource().loadModules(),
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun ModulesScreenEmptyPreview() {
    StudyPlannerTheme {
        ModulesScreen(
            modules = listOf(),
            modifier = Modifier.fillMaxSize()
        )
    }
}