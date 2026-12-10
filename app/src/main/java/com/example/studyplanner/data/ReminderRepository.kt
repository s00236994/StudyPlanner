package com.example.studyplanner.data

interface ReminderRepository {
    fun scheduleReminder(assignmentTitle: String)
}