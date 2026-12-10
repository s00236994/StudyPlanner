package com.example.studyplanner.test

import androidx.activity.ComponentActivity
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.example.studyplanner.R
import com.example.studyplanner.StudyPlannerApp
import com.example.studyplanner.StudyPlannerScreen
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class StudyPlannerScreenNavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController

    @Before
    fun setupStudyPlannerNavHost() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            StudyPlannerApp(
                windowSize = WindowWidthSizeClass.Compact,
                navController = navController
            )
        }
    }

    @Test
    fun studyPlannerNavHost_verifyStartDestination() {
        navController.assertCurrentRouteName(StudyPlannerScreen.Dashboard.name)
    }

    @Test
    fun studyPlannerNavHost_verifyBackNavigationNotShownOnDashboard() {
        val backText = composeTestRule.activity.getString(R.string.back_button)
        composeTestRule.onNodeWithContentDescription(backText).assertDoesNotExist()
    }

    @Test
    fun studyPlannerNavHost_clickAssignmentsTab_navigatesToAssignments() {
        composeTestRule.onNodeWithStringId(R.string.assignments).performClick()
        navController.assertCurrentRouteName(StudyPlannerScreen.Assignments.name)
    }

    @Test
    fun studyPlannerNavHost_clickBackOnAssignments_navigatesToDashboard() {
        composeTestRule.onNodeWithStringId(R.string.assignments).performClick()
        performNavigateUp()
        navController.assertCurrentRouteName(StudyPlannerScreen.Dashboard.name)
    }

    @Test
    fun studyPlannerNavHost_clickAddOnAssignments_navigatesToAssignmentEntry() {
        navigateToAssignmentEntry()
        navController.assertCurrentRouteName(StudyPlannerScreen.AssignmentEntry.name)
    }

    @Test
    fun studyPlannerNavHost_clickBackOnAssignmentEntry_navigatesToAssignments() {
        navigateToAssignmentEntry()
        performNavigateUp()
        navController.assertCurrentRouteName(StudyPlannerScreen.Assignments.name)
    }

    @Test
    fun studyPlannerNavHost_clickAddOnModules_navigatesToModuleEntry() {
        composeTestRule.onNodeWithStringId(R.string.modules).performClick()
        val addModuleText = composeTestRule.activity.getString(R.string.add_module)
        composeTestRule.onNodeWithContentDescription(addModuleText).performClick()
        navController.assertCurrentRouteName(StudyPlannerScreen.ModuleEntry.name)
    }

    @Test
    fun studyPlannerNavHost_clickFocusTab_navigatesToGeneralFocus() {
        composeTestRule.onNodeWithStringId(R.string.focus).performClick()
        navController.assertCurrentRouteName("${StudyPlannerScreen.Focus.name}/{assignmentId}")
        val generalStudyText = composeTestRule.activity.getString(
            R.string.studying_title,
            composeTestRule.activity.getString(R.string.general_study)
        )
        composeTestRule.onNodeWithText(generalStudyText).assertExists()
    }

    private fun navigateToAssignmentEntry() {
        composeTestRule.onNodeWithStringId(R.string.assignments).performClick()
        val addAssignmentText = composeTestRule.activity.getString(R.string.add_assignment)
        composeTestRule.onNodeWithContentDescription(addAssignmentText).performClick()
    }

    private fun performNavigateUp() {
        val backText = composeTestRule.activity.getString(R.string.back_button)
        composeTestRule.onNodeWithContentDescription(backText).performClick()
    }
}