package com.example.studyplanner

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.studyplanner.ui.AppViewModelProvider
import com.example.studyplanner.ui.assignment.AssignmentDetailsScreen
import com.example.studyplanner.ui.assignment.AssignmentDetailsViewModel
import com.example.studyplanner.ui.assignment.AssignmentEditScreen
import com.example.studyplanner.ui.assignment.AssignmentEntryScreen
import com.example.studyplanner.ui.assignment.AssignmentList
import com.example.studyplanner.ui.assignment.toAssignment
import com.example.studyplanner.ui.focus.FocusScreen
import com.example.studyplanner.ui.focus.FocusViewModel
import com.example.studyplanner.ui.focus.formatTime
import com.example.studyplanner.ui.home.DashboardScreen
import com.example.studyplanner.ui.home.HomeViewModel
import com.example.studyplanner.ui.module.ModuleEditScreen
import com.example.studyplanner.ui.module.ModuleEditViewModel
import com.example.studyplanner.ui.module.ModuleEntryScreen
import com.example.studyplanner.ui.module.ModulesScreen
import com.example.studyplanner.ui.module.ModulesViewModel
import com.example.studyplanner.ui.utils.StudyPlannerNavigationType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class StudyPlannerScreen(@StringRes val title: Int) {
    Dashboard(title = R.string.dashboard),
    Assignments(title = R.string.assignments),
    AssignmentDetails(title = R.string.assignment_details),
    AssignmentEntry(title = R.string.add_assignment),
    AssignmentEdit(title = R.string.edit_assignment),
    Modules(title = R.string.modules),
    ModuleEntry(title = R.string.add_module),
    ModuleEdit(title = R.string.edit_module),
    Focus(title = R.string.focus_session)
}

private data class NavigationItemContent(
    val screen: StudyPlannerScreen,
    val icon: ImageVector,
    val text: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyPlannerAppBar(
    currentScreen: StudyPlannerScreen,
    canNavigateBack: Boolean,
    navigateUp: () -> Unit,
    modifier: Modifier = Modifier
) {
    TopAppBar(
        title = { Text(stringResource(currentScreen.title)) },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        modifier = modifier,
        navigationIcon = {
            if (canNavigateBack) {
                IconButton(onClick = navigateUp) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.back_button)
                    )
                }
            }
        }
    )
}

@Composable
private fun StudyPlannerBottomNavigationBar(
    currentScreen: StudyPlannerScreen,
    onTabPressed: (StudyPlannerScreen) -> Unit,
    navigationItemContentList: List<NavigationItemContent>,
    modifier: Modifier = Modifier
) {
    NavigationBar(modifier = modifier) {
        for (navItem in navigationItemContentList) {
            NavigationBarItem(
                selected = currentScreen == navItem.screen,
                onClick = { onTabPressed(navItem.screen) },
                icon = {
                    Icon(
                        imageVector = navItem.icon,
                        contentDescription = navItem.text
                    )
                },
                label = { Text(text = navItem.text) }
            )
        }
    }
}

@Composable
private fun StudyPlannerNavigationRail(
    currentScreen: StudyPlannerScreen,
    onTabPressed: (StudyPlannerScreen) -> Unit,
    navigationItemContentList: List<NavigationItemContent>,
    modifier: Modifier = Modifier
) {
    NavigationRail(modifier = modifier) {
        for (navItem in navigationItemContentList) {
            NavigationRailItem(
                selected = currentScreen == navItem.screen,
                onClick = { onTabPressed(navItem.screen) },
                icon = {
                    Icon(
                        imageVector = navItem.icon,
                        contentDescription = navItem.text
                    )
                },
                label = { Text(text = navItem.text) }
            )
        }
    }
}

@Composable
fun StudyPlannerApp(
    windowSize: WindowWidthSizeClass,
    navController: NavHostController = rememberNavController()
) {

    val navigationType = when (windowSize) {
        WindowWidthSizeClass.Compact -> StudyPlannerNavigationType.BOTTOM_NAVIGATION
        WindowWidthSizeClass.Medium -> StudyPlannerNavigationType.NAVIGATION_RAIL
        WindowWidthSizeClass.Expanded -> StudyPlannerNavigationType.NAVIGATION_RAIL
        else -> StudyPlannerNavigationType.BOTTOM_NAVIGATION
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route
    val currentScreen = when (route) {
        "AssignmentDetails/{assignmentId}" -> StudyPlannerScreen.AssignmentDetails
        "AssignmentEdit/{assignmentId}" -> StudyPlannerScreen.AssignmentEdit
        "ModuleEdit/{moduleId}" -> StudyPlannerScreen.ModuleEdit
        "Focus/{assignmentId}" -> StudyPlannerScreen.Focus
        else -> StudyPlannerScreen.valueOf(route ?: StudyPlannerScreen.Dashboard.name)
    }

    val navigationItemContentList = listOf(
        NavigationItemContent(
            screen = StudyPlannerScreen.Dashboard,
            icon = Icons.Filled.Home,
            text = stringResource(R.string.dashboard)
        ),
        NavigationItemContent(
            screen = StudyPlannerScreen.Assignments,
            icon = Icons.Filled.DateRange,
            text = stringResource(R.string.assignments)
        ),
        NavigationItemContent(
            screen = StudyPlannerScreen.Modules,
            icon = Icons.AutoMirrored.Filled.List,
            text = stringResource(R.string.modules)
        ),
        NavigationItemContent(
            screen = StudyPlannerScreen.Focus,
            icon = Icons.Filled.PlayArrow,
            text = stringResource(R.string.focus)
        )
    )
    val onTabPressed: (StudyPlannerScreen) -> Unit = { screen ->
        navController.popBackStack(StudyPlannerScreen.Dashboard.name, inclusive = false)
        when (screen) {
            StudyPlannerScreen.Dashboard -> {}
            StudyPlannerScreen.Focus -> navController.navigate("${StudyPlannerScreen.Focus.name}/0")
            else -> navController.navigate(screen.name)
        }
    }
    Scaffold(
        topBar = {
            StudyPlannerAppBar(
                currentScreen = currentScreen,
                canNavigateBack = navController.previousBackStackEntry != null,
                navigateUp = { navController.navigateUp() }
            )
        },
        bottomBar = {
            if (navigationType == StudyPlannerNavigationType.BOTTOM_NAVIGATION) {
                StudyPlannerBottomNavigationBar(
                    currentScreen = currentScreen,
                    onTabPressed = onTabPressed,
                    navigationItemContentList = navigationItemContentList,
                    modifier = Modifier.testTag(stringResource(R.string.navigation_bottom))
                )
            }
        }
    ) { innerPadding ->
        Row(modifier = Modifier.padding(innerPadding)) {
            if (navigationType == StudyPlannerNavigationType.NAVIGATION_RAIL) {
                StudyPlannerNavigationRail(
                    currentScreen = currentScreen,
                    onTabPressed = onTabPressed,
                    navigationItemContentList = navigationItemContentList,
                    modifier = Modifier.testTag(stringResource(R.string.navigation_rail))
                )
            }
            NavHost(
                navController = navController,
                startDestination = StudyPlannerScreen.Dashboard.name,
                modifier = Modifier.weight(1f)
            ) {
                composable(route = StudyPlannerScreen.Dashboard.name) {
                    val homeViewModel: HomeViewModel =
                        viewModel(factory = AppViewModelProvider.Factory)
                    val homeUiState by homeViewModel.homeUiState.collectAsState()
                    val modulesUiState by homeViewModel.modulesUiState.collectAsState()
                    val focusMinutes by homeViewModel.focusMinutes.collectAsState()
                    DashboardScreen(
                        assignments = homeUiState.assignmentList,
                        modules = modulesUiState.moduleList,
                        focusMinutes = focusMinutes,
                        modifier = Modifier.fillMaxSize(),
                        onAssignmentClick = {
                            navController.navigate("${StudyPlannerScreen.AssignmentDetails.name}/${it.id}")
                        }
                    )
                }
                composable(route = StudyPlannerScreen.Assignments.name) {
                    val homeViewModel: HomeViewModel =
                        viewModel(factory = AppViewModelProvider.Factory)
                    val homeUiState by homeViewModel.homeUiState.collectAsState()
                    val modulesUiState by homeViewModel.modulesUiState.collectAsState()
                    AssignmentList(
                        assignments = homeUiState.assignmentList,
                        modules = modulesUiState.moduleList,
                        modifier = Modifier.fillMaxSize(),
                        onAssignmentClick = {
                            navController.navigate("${StudyPlannerScreen.AssignmentDetails.name}/${it.id}")
                        },
                        onAddAssignmentClick = {
                            navController.navigate(StudyPlannerScreen.AssignmentEntry.name)
                        }
                    )
                }
                composable(
                    route = "${StudyPlannerScreen.AssignmentDetails.name}/{${AssignmentDetailsViewModel.ASSIGNMENT_ID_ARG}}",
                    arguments = listOf(navArgument(AssignmentDetailsViewModel.ASSIGNMENT_ID_ARG) {
                        type = NavType.IntType
                    })
                ) {
                    val detailsViewModel: AssignmentDetailsViewModel =
                        viewModel(factory = AppViewModelProvider.Factory)
                    val detailsUiState by detailsViewModel.uiState.collectAsState()
                    val modulesUiState by detailsViewModel.modulesUiState.collectAsState()
                    val coroutineScope = rememberCoroutineScope()
                    val assignment = detailsUiState.assignmentDetails.toAssignment()
                    val studySessions by detailsViewModel.studySessions.collectAsState()

                    AssignmentDetailsScreen(
                        assignment = assignment,
                        moduleName = modulesUiState.moduleList
                            .find { it.id == assignment.moduleId }?.name ?: "",
                        modifier = Modifier.fillMaxSize(),
                        isLandscape = navigationType == StudyPlannerNavigationType.NAVIGATION_RAIL,
                        photo = detailsViewModel.photo,
                        onPhotoCaptured = { detailsViewModel.updatePhoto(it) },
                        studySessions = studySessions,
                        onStartFocusButtonClicked = {
                            navController.navigate("${StudyPlannerScreen.Focus.name}/${assignment.id}")
                        },
                        onEditButtonClicked = {
                            navController.navigate("${StudyPlannerScreen.AssignmentEdit.name}/${assignment.id}")
                        },
                        onDoneButtonClicked = { detailsViewModel.markAsDone() },
                        onDeleteButtonClicked = {
                            coroutineScope.launch {
                                detailsViewModel.deleteAssignment()
                                navController.navigateUp()
                            }
                        }
                    )
                }
                composable(route = StudyPlannerScreen.AssignmentEntry.name) {
                    AssignmentEntryScreen(
                        navigateBack = { navController.navigateUp() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                composable(
                    route = "${StudyPlannerScreen.AssignmentEdit.name}/{${AssignmentDetailsViewModel.ASSIGNMENT_ID_ARG}}",
                    arguments = listOf(navArgument(AssignmentDetailsViewModel.ASSIGNMENT_ID_ARG) {
                        type = NavType.IntType
                    })
                ) {
                    AssignmentEditScreen(
                        navigateBack = { navController.navigateUp() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                composable(route = StudyPlannerScreen.Modules.name) {
                    val modulesViewModel: ModulesViewModel =
                        viewModel(factory = AppViewModelProvider.Factory)
                    val modulesUiState by modulesViewModel.modulesUiState.collectAsState()
                    ModulesScreen(
                        modules = modulesUiState.moduleList,
                        modifier = Modifier.fillMaxSize(),
                        onAddModuleClick = {
                            navController.navigate(StudyPlannerScreen.ModuleEntry.name)
                        },
                        onEditModuleClick = {
                            navController.navigate("${StudyPlannerScreen.ModuleEdit.name}/${it.id}")
                        },
                        onDeleteModuleClick = { modulesViewModel.deleteModule(it) }
                    )
                }
                composable(route = StudyPlannerScreen.ModuleEntry.name) {
                    ModuleEntryScreen(
                        navigateBack = { navController.navigateUp() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                composable(
                    route = "${StudyPlannerScreen.ModuleEdit.name}/{${ModuleEditViewModel.MODULE_ID_ARG}}",
                    arguments = listOf(navArgument(ModuleEditViewModel.MODULE_ID_ARG) {
                        type = NavType.IntType
                    })
                ) {
                    ModuleEditScreen(
                        navigateBack = { navController.navigateUp() },
                        modifier = Modifier.fillMaxSize()
                    )
                }
                composable(
                    route = "${StudyPlannerScreen.Focus.name}/{${AssignmentDetailsViewModel.ASSIGNMENT_ID_ARG}}",
                    arguments = listOf(navArgument(AssignmentDetailsViewModel.ASSIGNMENT_ID_ARG) {
                        type = NavType.IntType
                    })
                ) {
                    val focusViewModel: FocusViewModel =
                        viewModel(factory = AppViewModelProvider.Factory)
                    val focusUiState by focusViewModel.uiState.collectAsState()
                    val assignmentTitle by focusViewModel.assignmentTitle.collectAsState()
                    val coroutineScope = rememberCoroutineScope()

                    val sensorManager = LocalContext.current
                        .getSystemService(Context.SENSOR_SERVICE) as SensorManager

                    DisposableEffect(Unit) {
                        val listener = object : SensorEventListener {

                            override fun onSensorChanged(event: SensorEvent) {
                                when (event.sensor.type) {
                                    Sensor.TYPE_ACCELEROMETER -> {
                                        focusViewModel.onAccelerometerChanged(event.values[2])
                                    }

                                    Sensor.TYPE_LIGHT -> {
                                        focusViewModel.onLightChanged(event.values[0])
                                    }
                                }
                            }

                            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
                        }

                        sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { sensor ->
                            sensorManager.registerListener(
                                listener,
                                sensor,
                                SensorManager.SENSOR_DELAY_NORMAL
                            )
                        }

                        sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)?.let { sensor ->
                            sensorManager.registerListener(
                                listener,
                                sensor,
                                SensorManager.SENSOR_DELAY_NORMAL
                            )
                        }

                        onDispose {
                            sensorManager.unregisterListener(listener)
                        }
                    }

                    LaunchedEffect(focusUiState.isRunning) {
                        while (focusUiState.isRunning) {
                            delay(1000)
                            focusViewModel.tick()
                        }
                    }

                    FocusScreen(
                        assignmentTitle = if (assignmentTitle == "") {
                            stringResource(R.string.general_study)
                        } else {
                            assignmentTitle
                        },
                        timerText = formatTime(focusUiState.secondsLeft),
                        statusText = if (focusUiState.isRunning) {
                            stringResource(R.string.timer_running)
                        } else if (focusUiState.distractions > 0) {
                            stringResource(R.string.paused_phone_picked_up)
                        } else {
                            stringResource(R.string.place_phone_face_down)
                        },
                        distractions = focusUiState.distractions,
                        lightLevel = focusUiState.lightLevel,
                        showLightWarning = focusUiState.showLightWarning,
                        modifier = Modifier.fillMaxSize(),
                        isLandscape = navigationType == StudyPlannerNavigationType.NAVIGATION_RAIL,
                        isRunning = focusUiState.isRunning,
                        onStartButtonClicked = { focusViewModel.startTimer() },
                        onPauseButtonClicked = { focusViewModel.pauseTimer() },
                        onFinishButtonClicked = {
                            focusViewModel.pauseTimer()
                            coroutineScope.launch {
                                focusViewModel.saveSession()
                                navController.navigateUp()
                            }
                        }
                    )
                }
            }
        }
    }
}