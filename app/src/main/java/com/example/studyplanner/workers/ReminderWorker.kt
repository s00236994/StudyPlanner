package com.example.studyplanner.workers

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.studyplanner.R

// WorkManager worker -  Runs in the background and shows
// a "Reminder set" notification for the assignment that was just saved
class ReminderWorker(ctx: Context, params: WorkerParameters) : CoroutineWorker(ctx, params) {

    override suspend fun doWork(): Result {
        val assignmentTitle = inputData.getString(KEY_ASSIGNMENT_TITLE)

        return try {
            makeStatusNotification(
                applicationContext.resources.getString(R.string.reminder_set, assignmentTitle),
                applicationContext
            )
            Result.success()
        } catch (throwable: Throwable) {
            Result.failure()
        }
    }
}