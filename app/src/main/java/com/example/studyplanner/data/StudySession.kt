package com.example.studyplanner.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySession(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val assignmentId: Int,
    val startTime: Long,
    val durationMinutes: Int,
    val distractions: Int,
    val averageLux: Float
)
