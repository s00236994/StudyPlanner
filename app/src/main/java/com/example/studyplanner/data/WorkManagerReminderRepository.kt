package com.example.studyplanner.data

import android.content.Context
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.example.studyplanner.workers.KEY_ASSIGNMENT_TITLE
import com.example.studyplanner.workers.ReminderWorker

class WorkManagerReminderRepository(context: Context) : ReminderRepository {

    private val workManager = WorkManager.getInstance(context)

    override fun scheduleReminder(assignmentTitle: String) {
        val reminderBuilder = OneTimeWorkRequestBuilder<ReminderWorker>()
        reminderBuilder.setInputData(workDataOf(KEY_ASSIGNMENT_TITLE to assignmentTitle))
        workManager.enqueue(reminderBuilder.build())
    }
}