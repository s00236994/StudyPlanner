package com.example.studyplanner.data

import kotlinx.coroutines.flow.Flow

class OfflineStudyPlannerRepository(
    private val moduleDao: ModuleDao,
    private val assignmentDao: AssignmentDao,
    private val studySessionDao: StudySessionDao
) : StudyPlannerRepository {

    override fun getAllModulesStream(): Flow<List<Module>> = moduleDao.getAllModules()

    override fun getModuleStream(id: Int): Flow<Module?> = moduleDao.getModule(id)

    override suspend fun insertModule(module: Module) = moduleDao.insert(module)

    override suspend fun deleteModule(module: Module) = moduleDao.delete(module)

    override suspend fun updateModule(module: Module) = moduleDao.update(module)

    override fun getAllAssignmentsStream(): Flow<List<Assignment>> =
        assignmentDao.getAllAssignments()

    override fun getAssignmentStream(id: Int): Flow<Assignment?> = assignmentDao.getAssignment(id)

    override suspend fun insertAssignment(assignment: Assignment) = assignmentDao.insert(assignment)

    override suspend fun deleteAssignment(assignment: Assignment) = assignmentDao.delete(assignment)

    override suspend fun updateAssignment(assignment: Assignment) = assignmentDao.update(assignment)

    override fun getAllStudySessionsStream(): Flow<List<StudySession>> =
        studySessionDao.getAllStudySessions()

    override suspend fun insertStudySession(studySession: StudySession) =
        studySessionDao.insert(studySession)

    override fun getFocusMinutesSinceStream(since: Long): Flow<Int?> =
        studySessionDao.getFocusMinutesSince(since)

    override fun getStudySessionsForAssignmentStream(assignmentId: Int): Flow<List<StudySession>> =
        studySessionDao.getStudySessionsForAssignment(assignmentId)
}