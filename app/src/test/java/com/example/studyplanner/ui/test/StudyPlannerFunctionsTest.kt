package com.example.studyplanner.ui.test

import com.example.studyplanner.data.Assignment
import com.example.studyplanner.data.Module
import com.example.studyplanner.ui.assignment.AssignmentDetails
import com.example.studyplanner.ui.assignment.daysLeft
import com.example.studyplanner.ui.assignment.daysOverdue
import com.example.studyplanner.ui.assignment.toAssignment
import com.example.studyplanner.ui.assignment.toAssignmentDetails
import com.example.studyplanner.ui.focus.formatTime
import com.example.studyplanner.ui.module.ModuleDetails
import com.example.studyplanner.ui.module.toModule
import com.example.studyplanner.ui.module.toModuleDetails
import org.junit.Assert.assertEquals
import org.junit.Test

class StudyPlannerFunctionsTest {

    private val oneDay = 86_400_000L

    private val assignment = Assignment(
        id = 3,
        moduleId = 2,
        title = "Lab 5",
        dueDate = 1_800_000_000_000L,
        priority = "High",
        status = "In progress",
        notes = "Bring laptop",
        photoPath = null
    )

    @Test
    fun formatTime_fullSession_returns25Minutes() {
        assertEquals("25:00", formatTime(1500))
    }

    @Test
    fun formatTime_secondsUnderTen_padsWithZero() {
        assertEquals("1:05", formatTime(65))
    }

    @Test
    fun formatTime_zeroSeconds_returnsZero() {
        assertEquals("0:00", formatTime(0))
    }

    @Test
    fun daysLeft_dueInTwoDays_returnsTwo() {
        val dueDate = System.currentTimeMillis() + 2 * oneDay
        assertEquals(2L, daysLeft(dueDate))
    }

    @Test
    fun daysOverdue_dueThreeDaysAgo_returnsThree() {
        val dueDate = System.currentTimeMillis() - 3 * oneDay
        assertEquals(3L, daysOverdue(dueDate))
    }

    @Test
    fun assignmentToDetails_keepsAllFields() {
        val details = assignment.toAssignmentDetails()

        assertEquals(3, details.id)
        assertEquals(2, details.moduleId)
        assertEquals("Lab 5", details.title)
        assertEquals("High", details.priority)
        assertEquals("In progress", details.status)
        assertEquals("Bring laptop", details.notes)
    }

    @Test
    fun assignmentRoundTrip_returnsSameAssignment() {
        val result = assignment.toAssignmentDetails().toAssignment()
        assertEquals(assignment, result)
    }

    @Test
    fun newAssignmentDetails_defaults_mediumPriorityAndToDo() {
        val details = AssignmentDetails()

        assertEquals("Medium", details.priority)
        assertEquals("To do", details.status)
        assertEquals(0, details.moduleId)
        assertEquals(0L, details.dueDate)
    }

    @Test
    fun moduleDetailsToModule_keepsCodeAndName() {
        val module = ModuleDetails(id = 1, code = "MAD", name = "Mobile Application Development").toModule()

        assertEquals(Module(1, "MAD", "Mobile Application Development"), module)
    }

    @Test
    fun moduleRoundTrip_returnsSameModule() {
        val module = Module(4, "PD", "Professional Development")
        assertEquals(module, module.toModuleDetails().toModule())
    }
}