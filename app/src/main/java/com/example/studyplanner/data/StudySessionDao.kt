package com.example.studyplanner.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(studySession: StudySession)

    @Query("SELECT * from study_sessions ORDER BY startTime DESC")
    fun getAllStudySessions(): Flow<List<StudySession>>

    @Query("SELECT SUM(durationMinutes) FROM study_sessions WHERE startTime >= :since")
    fun getFocusMinutesSince(since: Long): Flow<Int?>

    @Query("SELECT * from study_sessions WHERE assignmentId = :assignmentId ORDER BY startTime DESC")
    fun getStudySessionsForAssignment(assignmentId: Int): Flow<List<StudySession>>
}