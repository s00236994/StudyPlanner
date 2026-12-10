package com.example.studyplanner

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.studyplanner.data.Assignment
import com.example.studyplanner.data.AssignmentDao
import com.example.studyplanner.data.Module
import com.example.studyplanner.data.ModuleDao
import com.example.studyplanner.data.StudyPlannerDatabase
import com.example.studyplanner.data.StudySession
import com.example.studyplanner.data.StudySessionDao
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class StudyPlannerDaoTest {

    private lateinit var moduleDao: ModuleDao
    private lateinit var assignmentDao: AssignmentDao
    private lateinit var studySessionDao: StudySessionDao
    private lateinit var studyPlannerDatabase: StudyPlannerDatabase

    private val module1 = Module(1, "WP2", "Web Programming 2")
    private val module2 = Module(2, "MAD", "Mobile Application Development")

    private val assignment1 = Assignment(1, 1, "Lab 5", 1000L, "High", "To do", "", null)
    private val assignment2 = Assignment(2, 2, "Project", 2000L, "Medium", "To do", "", null)

    @Before
    fun createDb() {
        val context: Context = ApplicationProvider.getApplicationContext()
        studyPlannerDatabase =
            Room.inMemoryDatabaseBuilder(context, StudyPlannerDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        moduleDao = studyPlannerDatabase.moduleDao()
        assignmentDao = studyPlannerDatabase.assignmentDao()
        studySessionDao = studyPlannerDatabase.studySessionDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        studyPlannerDatabase.close()
    }

    private suspend fun addTwoAssignmentsToDb() {
        assignmentDao.insert(assignment1)
        assignmentDao.insert(assignment2)
    }

    @Test
    @Throws(Exception::class)
    fun daoInsert_insertsAssignmentIntoDB() = runBlocking {
        assignmentDao.insert(assignment1)
        val allAssignments = assignmentDao.getAllAssignments().first()
        assertEquals(assignment1, allAssignments[0])
    }

    @Test
    @Throws(Exception::class)
    fun daoGetAllAssignments_returnsAssignmentsOrderedByDueDate() = runBlocking {
        assignmentDao.insert(assignment2)
        assignmentDao.insert(assignment1)
        val allAssignments = assignmentDao.getAllAssignments().first()
        assertEquals(assignment1, allAssignments[0])
        assertEquals(assignment2, allAssignments[1])
    }

    @Test
    @Throws(Exception::class)
    fun daoGetAssignment_returnsAssignmentById() = runBlocking {
        addTwoAssignmentsToDb()
        val assignment = assignmentDao.getAssignment(2).first()
        assertEquals(assignment2, assignment)
    }

    @Test
    @Throws(Exception::class)
    fun daoUpdateAssignment_updatesStatusInDB() = runBlocking {
        addTwoAssignmentsToDb()
        assignmentDao.update(assignment1.copy(status = "Done"))
        val assignment = assignmentDao.getAssignment(1).first()
        assertEquals("Done", assignment?.status)
    }

    @Test
    @Throws(Exception::class)
    fun daoDeleteAssignments_deletesAllAssignmentsFromDB() = runBlocking {
        addTwoAssignmentsToDb()
        assignmentDao.delete(assignment1)
        assignmentDao.delete(assignment2)
        val allAssignments = assignmentDao.getAllAssignments().first()
        assertTrue(allAssignments.isEmpty())
    }

    @Test
    @Throws(Exception::class)
    fun daoGetDeletedAssignment_returnsNull() = runBlocking {
        assignmentDao.insert(assignment1)
        assignmentDao.delete(assignment1)
        val assignment = assignmentDao.getAssignment(1).first()
        assertNull(assignment)
    }

    @Test
    @Throws(Exception::class)
    fun daoGetAllModules_returnsModulesOrderedByCode() = runBlocking {
        moduleDao.insert(module1)
        moduleDao.insert(module2)
        val allModules = moduleDao.getAllModules().first()
        assertEquals(module2, allModules[0])
        assertEquals(module1, allModules[1])
    }

    @Test
    @Throws(Exception::class)
    fun daoGetFocusMinutesSince_returnsSumOfMinutes() = runBlocking {
        studySessionDao.insert(StudySession(1, 1, 5000L, 25, 0, 0f))
        studySessionDao.insert(StudySession(2, 1, 6000L, 10, 1, 0f))
        val totalMinutes = studySessionDao.getFocusMinutesSince(0L).first()
        assertEquals(35, totalMinutes)
    }

    @Test
    @Throws(Exception::class)
    fun daoGetFocusMinutesSince_noSessions_returnsNull() = runBlocking {
        val totalMinutes = studySessionDao.getFocusMinutesSince(0L).first()
        assertNull(totalMinutes)
    }
}