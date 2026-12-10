package com.example.studyplanner.ui.assignment

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studyplanner.R
import com.example.studyplanner.data.Assignment
import com.example.studyplanner.data.Datasource
import com.example.studyplanner.data.Module
import com.example.studyplanner.ui.theme.StudyPlannerTheme


@Composable
fun AssignmentList(
    assignments: List<Assignment>,
    modules: List<Module>,
    modifier: Modifier = Modifier,
    onAssignmentClick: (Assignment) -> Unit = {},
    onAddAssignmentClick: () -> Unit = {}
) {
    Box(modifier = modifier) {
        if (assignments.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.no_assignments_yet),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = stringResource(R.string.tap_plus_to_add),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        } else {
            LazyColumn {
                items(assignments) { assignment ->
                    val moduleName = modules.find { it.id == assignment.moduleId }?.name ?: ""
                    AssignmentCard(
                        assignment = assignment,
                        moduleName = moduleName,
                        modifier = Modifier.padding(8.dp),
                        onClick = { onAssignmentClick(assignment) }
                    )
                }
            }
        }
        FloatingActionButton(
            onClick = onAddAssignmentClick,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(R.string.add_assignment)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
fun AssignmentListPreview() {
    StudyPlannerTheme {
        AssignmentList(
            assignments = Datasource().loadAssignments(),
            modules = Datasource().loadModules()
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AssignmentListEmptyPreview() {
    StudyPlannerTheme {
        AssignmentList(
            assignments = emptyList(),
            modules = Datasource().loadModules()
        )
    }
}