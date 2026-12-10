package com.example.studyplanner.data

import android.content.Context

interface AppContainer {
    val studyPlannerRepository: StudyPlannerRepository
    val reminderRepository: ReminderRepository
}

class AppDataContainer(private val context: Context) : AppContainer {

    override val studyPlannerRepository: StudyPlannerRepository by lazy {
        val database = StudyPlannerDatabase.getDatabase(context)
        OfflineStudyPlannerRepository(
            database.moduleDao(),
            database.assignmentDao(),
            database.studySessionDao()
        )
    }

    override val reminderRepository: ReminderRepository = WorkManagerReminderRepository(context)

}