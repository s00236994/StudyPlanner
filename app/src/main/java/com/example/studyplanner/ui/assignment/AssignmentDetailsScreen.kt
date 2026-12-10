package com.example.studyplanner.ui.assignment

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.studyplanner.R
import com.example.studyplanner.data.Assignment
import com.example.studyplanner.data.Datasource
import com.example.studyplanner.data.StudySession
import com.example.studyplanner.ui.theme.StudyPlannerTheme

@Composable
fun AssignmentDetailsScreen(
    assignment: Assignment,
    moduleName: String,
    modifier: Modifier = Modifier,
    isLandscape: Boolean = false,
    photo: Bitmap? = null,
    onPhotoCaptured: (Bitmap) -> Unit = {},
    studySessions: List<StudySession> = listOf(),
    onStartFocusButtonClicked: () -> Unit = {},
    onEditButtonClicked: () -> Unit = {},
    onDoneButtonClicked: () -> Unit = {},
    onDeleteButtonClicked: () -> Unit = {}
) {
    var deleteConfirmationRequired by rememberSaveable { mutableStateOf(false) }

    if (isLandscape) {
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            DetailsPhoto(
                photo = photo,
                onPhotoCaptured = onPhotoCaptured,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
            DetailsInfo(
                assignment = assignment,
                moduleName = moduleName,
                onStartFocusButtonClicked = onStartFocusButtonClicked,
                studySessions = studySessions,
                onEditButtonClicked = onEditButtonClicked,
                onDoneButtonClicked = onDoneButtonClicked,
                onDeleteButtonClicked = { deleteConfirmationRequired = true },
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            )
        }
    } else {
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            DetailsPhoto(
                photo = photo,
                onPhotoCaptured = onPhotoCaptured,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp)
            )
            DetailsInfo(
                assignment = assignment,
                moduleName = moduleName,
                studySessions = studySessions,
                onStartFocusButtonClicked = onStartFocusButtonClicked,
                onEditButtonClicked = onEditButtonClicked,
                onDoneButtonClicked = onDoneButtonClicked,
                onDeleteButtonClicked = { deleteConfirmationRequired = true }
            )
        }
    }

    if (deleteConfirmationRequired) {
        DeleteConfirmationDialog(
            onDeleteConfirm = {
                deleteConfirmationRequired = false
                onDeleteButtonClicked()
            },
            onDeleteCancel = { deleteConfirmationRequired = false }
        )
    }
}

@Composable
fun DetailsPhoto(
    photo: Bitmap?,
    onPhotoCaptured: (Bitmap) -> Unit,
    modifier: Modifier = Modifier
) {
    var showCamera by rememberSaveable { mutableStateOf(false) }

    Card(modifier = modifier) {
        if (showCamera) {
            AssignmentCamera(
                onPhotoCaptured = {
                    onPhotoCaptured(it)
                    showCamera = false
                },
                onCancel = { showCamera = false },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(8.dp)
            )
        } else if (photo != null) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    bitmap = photo.asImageBitmap(),
                    contentDescription = stringResource(R.string.assignment_photo),
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
                TextButton(onClick = { showCamera = true }) {
                    Text(text = stringResource(R.string.retake_photo))
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(text = stringResource(R.string.no_photo_yet))
                Button(onClick = { showCamera = true }) {
                    Text(text = stringResource(R.string.take_photo))
                }
            }
        }
    }
}

@Composable
fun DetailsInfo(
    assignment: Assignment,
    moduleName: String,
    studySessions: List<StudySession>,
    onStartFocusButtonClicked: () -> Unit,
    onEditButtonClicked: () -> Unit,
    onDoneButtonClicked: () -> Unit,
    onDeleteButtonClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dueText = if (assignment.dueDate < System.currentTimeMillis()) {
        stringResource(R.string.overdue_by_days, daysOverdue(assignment.dueDate))
    } else {
        stringResource(R.string.due_in_days, daysLeft(assignment.dueDate))
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = assignment.title,
            style = MaterialTheme.typography.headlineSmall
        )
        Text(
            text = stringResource(R.string.module_and_due, moduleName, dueText),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            text = stringResource(
                R.string.priority_status,
                assignment.priority,
                assignment.status
            ),
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = stringResource(R.string.notes),
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = if (assignment.notes.isEmpty()) {
                stringResource(R.string.no_notes)
            } else {
                assignment.notes
            },
            style = MaterialTheme.typography.bodyMedium
        )

        Text(
            text = stringResource(R.string.focus_sessions),
            style = MaterialTheme.typography.titleMedium
        )
        if (studySessions.isEmpty()) {
            Text(
                text = stringResource(R.string.no_focus_sessions_yet),
                style = MaterialTheme.typography.bodyMedium
            )
        } else {
            var totalMinutes = 0
            for (session in studySessions) {
                totalMinutes += session.durationMinutes
            }
            Text(
                text = stringResource(
                    R.string.focus_sessions_summary,
                    studySessions.size,
                    totalMinutes
                ),
                style = MaterialTheme.typography.bodyMedium
            )
        }

        Button(
            onClick = onStartFocusButtonClicked,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(text = stringResource(R.string.start_focus_session))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onEditButtonClicked,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(R.string.edit))
            }
            OutlinedButton(
                onClick = onDoneButtonClicked,
                enabled = assignment.status != "Done",
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(R.string.done))
            }
            OutlinedButton(
                onClick = onDeleteButtonClicked,
                modifier = Modifier.weight(1f)
            ) {
                Text(text = stringResource(R.string.delete))
            }
        }
    }
}

@Composable
private fun DeleteConfirmationDialog(
    onDeleteConfirm: () -> Unit,
    onDeleteCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    AlertDialog(
        onDismissRequest = { },
        title = { Text(stringResource(R.string.attention)) },
        text = { Text(stringResource(R.string.delete_question)) },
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

fun daysOverdue(dueDate: Long): Long {
    val oneDay = 86_400_000L
    return (System.currentTimeMillis() - dueDate) / oneDay
}

fun daysLeft(dueDate: Long): Long {
    val oneDay = 86_400_000L
    return (dueDate - System.currentTimeMillis() + oneDay - 1) / oneDay
}

@Preview(showBackground = true)
@Composable
fun AssignmentDetailsScreenPreview() {
    StudyPlannerTheme {
        AssignmentDetailsScreen(
            assignment = Datasource().loadAssignments()[5],
            moduleName = "Mobile App Development"
        )
    }
}

@Preview(showBackground = true, widthDp = 800, heightDp = 360)
@Composable
fun AssignmentDetailsScreenLandscapePreview() {
    StudyPlannerTheme {
        AssignmentDetailsScreen(
            assignment = Datasource().loadAssignments()[5],
            moduleName = "Mobile App Development",
            isLandscape = true
        )
    }
}