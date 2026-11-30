package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.catalog.ExerciseCatalog
import com.example.data.local.ReminderSettings
import com.example.data.local.UserProfileEntity
import com.example.ui.screens.ActiveWorkoutPlayerScreen
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CreateWorkoutScreen
import com.example.ui.screens.ExerciseDetailScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WorkoutCalendarScreen
import com.example.ui.screens.WorkoutDetailScreen
import com.example.ui.screens.WorkoutsScreen
import com.example.ui.theme.FitProTheme
import com.example.ui.theme.LocalFitProColors
import com.example.ui.theme.ThemeMode
import com.example.ui.viewmodel.AiCoachViewModel
import com.example.ui.viewmodel.DashboardViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.NutritionViewModel
import com.example.ui.viewmodel.ProgressViewModel
import com.example.ui.viewmodel.WorkoutViewModel
import kotlinx.coroutines.flow.StateFlow

object Routes {
    const val HOME = "home"
    const val WORKOUTS = "workouts"
    const val AI_COACH = "ai_coach"
    const val NUTRITION = "nutrition"
    const val PROGRESS = "progress"
    const val WORKOUT_DETAIL = "workout_detail/{programId}"
    const val EXERCISE_DETAIL = "exercise_detail/{exerciseId}"
    const val ACTIVE_PLAYER = "active_player"
    const val CREATE_WORKOUT = "create_workout"
    const val CALENDAR = "calendar"
    const val SETTINGS = "settings"

    fun workoutDetail(programId: String) = "workout_detail/$programId"
    fun exerciseDetail(exerciseId: String) = "exercise_detail/$exerciseId"
}

private data class TopTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val topTabs = listOf(
    TopTab(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "tab_home"),
    TopTab(Routes.WORKOUTS, "Workouts", Icons.Rounded.FitnessCenter, Icons.Outlined.FitnessCenter, "tab_workouts"),
    TopTab(Routes.AI_COACH, "Coach", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_coach"),
    TopTab(Routes.NUTRITION, "Nutrition", Icons.Rounded.Restaurant, Icons.Outlined.Restaurant, "tab_nutrition"),
    TopTab(Routes.PROGRESS, "Progress", Icons.Rounded.Insights, Icons.Outlined.Insights, "tab_progress")
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = FitProContainer(applicationContext)

        setContent {
            val mainViewModel: MainViewModel = viewModel(
                factory = MainViewModel.Factory(
                    container.authRepository,
                    container.preferencesManager,
                    container.reminderScheduler
                )
            )
            val showSplash by mainViewModel.showSplash.collectAsStateWithLifecycle()
            val themeMode by mainViewModel.themeMode.collectAsStateWithLifecycle()
            val currentUser by mainViewModel.currentUser.collectAsStateWithLifecycle()
            val authState by mainViewModel.authUiState.collectAsStateWithLifecycle()
            val reminderSettings by mainViewModel.reminderSettings.collectAsStateWithLifecycle()

            FitProTheme(themeMode = themeMode) {
                when {
                    showSplash -> SplashScreen()
                    currentUser == null -> AuthScreen(
                        authState = authState,
                        onSignUp = mainViewModel::signUp,
                        onLogin = mainViewModel::login,
                        onQuickStartProfile = mainViewModel::quickStartAthleteProfile,
                        onClearError = mainViewModel::clearAuthError
                    )
                    else -> {
                        val user = currentUser!!
                        key(user.userId) {
                            FitProAppShell(
                                user = user,
                                userFlow = mainViewModel.currentUser,
                                container = container,
                                themeMode = themeMode,
                                reminderSettings = reminderSettings,
                                onThemeChange = mainViewModel::setThemeMode,
                                onSaveProfile = mainViewModel::updateProfile,
                                onUpdateWorkoutReminder = mainViewModel::updateWorkoutReminder,
                                onUpdateHydrationReminder = mainViewModel::updateHydrationReminder,
                                onTestNotification = mainViewModel::sendTestNotification,
                                onSignOut = mainViewModel::signOut
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FitProAppShell(
    user: UserProfileEntity,
    userFlow: StateFlow<UserProfileEntity?>,
    container: FitProContainer,
    themeMode: ThemeMode,
    reminderSettings: ReminderSettings,
    onThemeChange: (ThemeMode) -> Unit,
    onSaveProfile: (UserProfileEntity) -> Unit,
    onUpdateWorkoutReminder: (Boolean, Int, Int) -> Unit,
    onUpdateHydrationReminder: (Boolean) -> Unit,
    onTestNotification: () -> Unit,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination

    val dashboardVm: DashboardViewModel = viewModel(
        key = "dash_${user.userId}",
        factory = DashboardViewModel.Factory(
            user.userId,
            userFlow,
            container.fitnessRepository,
            container.stepSensorManager,
            container.preferencesManager
        )
    )
    val workoutVm: WorkoutViewModel = viewModel(
        key = "work_${user.userId}",
        factory = WorkoutViewModel.Factory(
            user.userId,
            container.fitnessRepository,
            container.mediaTransportController
        )
    )
    val aiCoachVm: AiCoachViewModel = viewModel(
        key = "ai_${user.userId}",
        factory = AiCoachViewModel.Factory(
            user.userId,
            userFlow,
            container.aiRepository,
            container.fitnessRepository
        )
    )
    val nutritionVm: NutritionViewModel = viewModel(
        key = "nutri_${user.userId}",
        factory = NutritionViewModel.Factory(
            user.userId,
            userFlow,
            container.fitnessRepository
        )
    )
    val progressVm: ProgressViewModel = viewModel(
        key = "prog_${user.userId}",
        factory = ProgressViewModel.Factory(
            user.userId,
            userFlow,
            container.fitnessRepository
        )
    )

    val dashboardState by dashboardVm.uiState.collectAsStateWithLifecycle()
    val catalogState by workoutVm.catalogState.collectAsStateWithLifecycle()
    val activeSession by workoutVm.activeSession.collectAsStateWithLifecycle()
    val aiState by aiCoachVm.uiState.collectAsStateWithLifecycle()
    val nutritionState by nutritionVm.uiState.collectAsStateWithLifecycle()
    val progressState by progressVm.uiState.collectAsStateWithLifecycle()

    val showTopLevelNav = remember(currentDest) {
        topTabs.any { tab -> currentDest?.hierarchy?.any { it.route == tab.route } == true }
    }
    val accent = LocalFitProColors.current.electricAccent

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (showTopLevelNav && !useRail) {
                    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                        topTabs.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label, maxLines = 1) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = accent,
                                    selectedTextColor = accent,
                                    indicatorColor = accent.copy(alpha = 0.14f)
                                ),
                                modifier = Modifier.testTag(tab.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (showTopLevelNav && useRail) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        topTabs.forEach { tab ->
                            val selected = currentDest?.hierarchy?.any { it.route == tab.route } == true
                            NavigationRailItem(
                                selected = selected,
                                onClick = { navigateTopTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = accent,
                                    selectedTextColor = accent,
                                    indicatorColor = accent.copy(alpha = 0.14f)
                                )
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME
                    ) {
                        composable(Routes.HOME) {
                            HomeDashboardScreen(
                                user = user,
                                state = dashboardState,
                                onQuickStartWorkout = { program ->
                                    workoutVm.startWorkout(program)
                                    navController.navigate(Routes.ACTIVE_PLAYER)
                                },
                                onOpenCalendar = { navController.navigate(Routes.CALENDAR) },
                                onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                onStartStepSensor = dashboardVm::startStepSensorCollection,
                                onAddQuickSteps = dashboardVm::addQuickSteps
                            )
                        }
                        composable(Routes.WORKOUTS) {
                            WorkoutsScreen(
                                state = catalogState,
                                onSearchChange = workoutVm::setSearchQuery,
                                onSelectLevel = workoutVm::setLevelFilter,
                                onSelectMuscle = workoutVm::setMuscleFilter,
                                onSelectEquipment = workoutVm::setEquipmentFilter,
                                onOpenProgram = { prog -> navController.navigate(Routes.workoutDetail(prog.id)) },
                                onStartProgram = { prog ->
                                    workoutVm.startWorkout(prog)
                                    navController.navigate(Routes.ACTIVE_PLAYER)
                                },
                                onOpenExerciseDetail = { ex -> navController.navigate(Routes.exerciseDetail(ex.id)) },
                                onOpenCreateWorkout = { navController.navigate(Routes.CREATE_WORKOUT) },
                                onOpenCalendar = { navController.navigate(Routes.CALENDAR) },
                                onDeleteCustomWorkout = workoutVm::deleteCustomWorkout
                            )
                        }
                        composable(Routes.AI_COACH) {
                            AiCoachScreen(
                                state = aiState,
                                onSendPrompt = aiCoachVm::sendPrompt,
                                onGenerateSchedule = aiCoachVm::generateStructuredSchedule,
                                onSaveGeneratedPlan = aiCoachVm::saveGeneratedPlanToWorkoutsAndCalendar
                            )
                        }
                        composable(Routes.NUTRITION) {
                            NutritionScreen(
                                state = nutritionState,
                                onSearchChange = nutritionVm::setSearchQuery,
                                onLogFood = nutritionVm::logFood,
                                onLogCustomMeal = nutritionVm::logCustomMeal,
                                onDeleteLog = nutritionVm::deleteLog,
                                onAddWater = nutritionVm::addWater
                            )
                        }
                        composable(Routes.PROGRESS) {
                            ProgressScreen(
                                state = progressState,
                                onSelectWindow = progressVm::setReportWindow,
                                onLogWeight = progressVm::logWeight
                            )
                        }
                        composable(
                            route = Routes.WORKOUT_DETAIL,
                            arguments = listOf(navArgument("programId") { type = NavType.StringType })
                        ) { entry ->
                            val id = entry.arguments?.getString("programId") ?: ""
                            val prog = workoutVm.getProgramById(id)
                            if (prog != null) {
                                WorkoutDetailScreen(
                                    program = prog,
                                    onBack = { navController.popBackStack() },
                                    onStartWorkout = {
                                        workoutVm.startWorkout(it)
                                        navController.navigate(Routes.ACTIVE_PLAYER)
                                    },
                                    onScheduleProgram = { navController.navigate(Routes.CALENDAR) }
                                )
                            }
                        }
                        composable(
                            route = Routes.EXERCISE_DETAIL,
                            arguments = listOf(navArgument("exerciseId") { type = NavType.StringType })
                        ) { entry ->
                            val id = entry.arguments?.getString("exerciseId") ?: ""
                            val ex = ExerciseCatalog.findById(id)
                            if (ex != null) {
                                ExerciseDetailScreen(exercise = ex, onBack = { navController.popBackStack() })
                            }
                        }
                        composable(Routes.ACTIVE_PLAYER) {
                            val session = activeSession
                            if (session != null) {
                                ActiveWorkoutPlayerScreen(
                                    session = session,
                                    onBack = { navController.popBackStack() },
                                    onTogglePause = workoutVm::toggleWorkoutPause,
                                    onSelectExercise = workoutVm::selectExerciseIndex,
                                    onUpdateSet = workoutVm::updateSetLog,
                                    onToggleSetComplete = workoutVm::toggleSetComplete,
                                    onStartRest = workoutVm::startRestTimer,
                                    onSkipRest = workoutVm::skipRestTimer,
                                    onAdjustRest = workoutVm::adjustRestTimer,
                                    onMediaPlayPause = workoutVm::mediaPlayPause,
                                    onMediaNext = workoutVm::mediaNext,
                                    onMediaPrev = workoutVm::mediaPrevious,
                                    onMediaVolDown = workoutVm::mediaVolumeDown,
                                    onMediaVolUp = workoutVm::mediaVolumeUp,
                                    onFinishWorkout = workoutVm::finishWorkout,
                                    onDoneDismiss = {
                                        workoutVm.dismissActiveSession()
                                        navController.popBackStack(Routes.HOME, inclusive = false)
                                    }
                                )
                            }
                        }
                        composable(Routes.CREATE_WORKOUT) {
                            CreateWorkoutScreen(
                                onBack = { navController.popBackStack() },
                                onSaveWorkout = { title, sub, muscle, level, equip, ids ->
                                    workoutVm.saveCustomWorkout(title, sub, muscle, level, equip, ids) {
                                        navController.popBackStack()
                                    }
                                }
                            )
                        }
                        composable(Routes.CALENDAR) {
                            WorkoutCalendarScreen(
                                scheduleDays = catalogState.scheduleDays,
                                customWorkouts = catalogState.customWorkouts,
                                onBack = { navController.popBackStack() },
                                onScheduleDay = workoutVm::scheduleDay,
                                onClearDay = workoutVm::clearScheduleDay
                            )
                        }
                        composable(Routes.SETTINGS) {
                            ProfileSettingsScreen(
                                user = user,
                                themeMode = themeMode,
                                reminderSettings = reminderSettings,
                                onBack = { navController.popBackStack() },
                                onThemeChange = onThemeChange,
                                onSaveProfile = onSaveProfile,
                                onUpdateWorkoutReminder = onUpdateWorkoutReminder,
                                onUpdateHydrationReminder = onUpdateHydrationReminder,
                                onTestNotification = onTestNotification,
                                onSignOut = onSignOut
                            )
                        }
                    }
                }
            }
        }
    }
}
