package com.example.studyplanner.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assignments")
data class Assignment(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val moduleId: Int,
    val title: String,
    val dueDate: Long,
    val priority: String,
    val status: String,
    val notes: String,
    val photoPath: String? = null
)
