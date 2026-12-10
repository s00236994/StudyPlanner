package com.example.studyplanner.data

import kotlinx.coroutines.flow.Flow

interface StudyPlannerRepository {

    fun getAllModulesStream(): Flow<List<Module>>
    fun getModuleStream(id: Int): Flow<Module?>
    suspend fun insertModule(module: Module)
    suspend fun deleteModule(module: Module)
    suspend fun updateModule(module: Module)

    fun getAllAssignmentsStream(): Flow<List<Assignment>>
    fun getAssignmentStream(id: Int): Flow<Assignment?>
    suspend fun insertAssignment(assignment: Assignment)
    suspend fun deleteAssignment(assignment: Assignment)
    suspend fun updateAssignment(assignment: Assignment)

    fun getAllStudySessionsStream(): Flow<List<StudySession>>
    suspend fun insertStudySession(studySession: StudySession)
    fun getFocusMinutesSinceStream(since: Long): Flow<Int?>
    fun getStudySessionsForAssignmentStream(assignmentId: Int): Flow<List<StudySession>>
}