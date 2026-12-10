package com.example.studyplanner.data

import androidx.room.Entity
import androidx.room.PrimaryKey

//room entity for one assignment. Each object is one row in the assignments table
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

    // reserved for saving photos permanently in future (photos are currently kept in memory)
    val photoPath: String? = null
)
