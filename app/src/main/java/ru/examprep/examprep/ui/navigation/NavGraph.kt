package ru.examprep.examprep.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.NavType
import kotlinx.coroutines.launch
import ru.examprep.examprep.BuildConfig
import ru.examprep.examprep.OgeEgePrepApp
import ru.examprep.examprep.domain.model.ExamType
import ru.examprep.examprep.ui.screens.debug.DebugScreen
import ru.examprep.examprep.ui.screens.profile.AchievementsScreen
import ru.examprep.examprep.ui.screens.profile.AchievementsViewModel
import ru.examprep.examprep.ui.screens.profile.ProfileScreen
import ru.examprep.examprep.ui.screens.progress.ProgressScreen
import ru.examprep.examprep.ui.screens.progress.ProgressViewModel
import ru.examprep.examprep.ui.screens.settings.AppUpdateViewModel
import ru.examprep.examprep.ui.screens.settings.BankSyncViewModel
import ru.examprep.examprep.ui.screens.settings.SettingsScreen
import ru.examprep.examprep.ui.screens.settings.SettingsViewModel
import ru.examprep.examprep.ui.screens.splash.SplashScreen
import ru.examprep.examprep.ui.screens.stats.StatisticsScreen
import ru.examprep.examprep.ui.screens.stats.StatisticsViewModel
import ru.examprep.examprep.ui.screens.study.StudyScreen
import ru.examprep.examprep.ui.screens.study.StudyViewModel
import ru.examprep.examprep.ui.screens.study.SubjectTopicsScreen
import ru.examprep.examprep.ui.screens.study.SubjectTopicsViewModel
import ru.examprep.examprep.ui.screens.support.SupportScreen
import ru.examprep.examprep.ui.screens.theory.TheoryDetailScreen
import ru.examprep.examprep.ui.screens.theory.TheoryDetailViewModel
import ru.examprep.examprep.ui.screens.theory.TheorySubjectsScreen
import ru.examprep.examprep.ui.screens.theory.TheorySubjectsViewModel
import ru.examprep.examprep.ui.screens.theory.TheoryTopicsScreen
import ru.examprep.examprep.ui.screens.theory.TheoryTopicsViewModel
import ru.examprep.examprep.ui.screens.testrun.TestRunScreen
import ru.examprep.examprep.ui.screens.testrun.TestRunViewModel
import ru.examprep.examprep.ui.screens.testresult.TestResultScreen
import ru.examprep.examprep.ui.screens.testresult.TestResultViewModel
import ru.examprep.examprep.ui.screens.tests.SavedVariantsScreen
import ru.examprep.examprep.ui.screens.tests.TestsScreen
import ru.examprep.examprep.ui.screens.tests.TestsViewModel
import ru.examprep.examprep.ui.screens.tests.TopicPickerScreen
import ru.examprep.examprep.ui.screens.tests.TopicPickerViewModel
import java.net.URLDecoder
import java.net.URLEncoder

@Composable
fun AppNavGraph(
    app: OgeEgePrepApp,
    pendingOpenScreen: String? = null,
    onPendingOpenScreenConsumed: () -> Unit = {}
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    // Deep-link из push-уведомления (например, "Доступно обновление" -> сразу
    // открыть Настройки). Ждём, пока сплэш-экран завершит свою навигацию
    // иначе переход перезатрётся действием сплэша (popUpTo(Splash)).
    LaunchedEffect(pendingOpenScreen, currentRoute) {
        if (pendingOpenScreen == ru.examprep.examprep.notifications.NotificationHelper.SCREEN_SETTINGS &&
            currentRoute != null && currentRoute != Screen.Splash.route
        ) {
            navController.navigate(Screen.Settings.route)
            onPendingOpenScreenConsumed()
        }
    }

    // Тип экзамена, выбранный пользователем в настройках; экраны Учёба/Тесты/Прогресс
    // используют его, чтобы показывать задания нужного уровня (ОГЭ 9 класс / ЕГЭ 11 класс).
    val settingsViewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.factory(app))
    val examType by settingsViewModel.examType.collectAsState(initial = ExamType.OGE)

    val showBottomBar = currentRoute in listOf(
        Screen.Study.route, Screen.Tests.route, Screen.Progress.route, Screen.Profile.route
    )

    Scaffold(
        bottomBar = { if (showBottomBar) AppBottomNavBar(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Splash.route,
            modifier = Modifier.padding(padding)
        ) {
            composable(Screen.Splash.route) {
                SplashScreen(onFinished = {
                    navController.navigate(Screen.Study.route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                })
            }

            composable(Screen.Study.route) {
                val vm: StudyViewModel = viewModel(factory = StudyViewModel.factory(app) { examType })
                StudyScreen(
                    viewModel = vm,
                    onOpenSubject = { subject ->
                        val encodedName = URLEncoder.encode(subject.name, "UTF-8")
                        navController.navigate(Screen.SubjectTopics.createRoute(subject.id, encodedName))
                    },
                    onOpenSavedVariants = { navController.navigate(Screen.SavedVariants.route) },
                    onOpenProgress = { navController.navigate(Screen.Statistics.route) },
                    onOpenTheory = { navController.navigate(Screen.TheorySubjects.route) }
                )
            }

            composable(Screen.Tests.route) {
                val vm: TestsViewModel = viewModel(factory = TestsViewModel.factory(app) { examType })
                TestsScreen(
                    viewModel = vm,
                    onVariantReady = { variant ->
                        navController.navigate(Screen.TestRun.createRoute(variant.id))
                    },
                    onOpenQuickTest = { vm.generateQuickTest() },
                    onOpenTopicPicker = { navController.navigate(Screen.TopicPicker.route) }
                )
            }

            composable(Screen.Progress.route) {
                val vm: ProgressViewModel = viewModel(factory = ProgressViewModel.factory(app) { examType })
                val achievementsVm: AchievementsViewModel = viewModel(factory = AchievementsViewModel.factory(app))
                val achievements by achievementsVm.achievements.collectAsState()
                ProgressScreen(viewModel = vm, achievements = achievements)
            }

            composable(Screen.Profile.route) {
                val userName by settingsViewModel.userName.collectAsState(initial = "Пользователь")
                ProfileScreen(
                    userName = userName,
                    onOpenAchievements = { navController.navigate(Screen.Achievements.route) },
                    onOpenSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.Settings.route) {
                val bankSyncVm: BankSyncViewModel = viewModel(factory = BankSyncViewModel.factory(app))
                val appUpdateVm: AppUpdateViewModel = viewModel(factory = AppUpdateViewModel.factory(app))
                SettingsScreen(
                    viewModel = settingsViewModel,
                    bankSyncViewModel = bankSyncVm,
                    appUpdateViewModel = appUpdateVm,
                    onBack = { navController.popBackStack() },
                    onOpenDebug = { navController.navigate(Screen.Debug.route) },
                    onOpenSupport = { navController.navigate(Screen.Support.route) },
                    onInstallApk = { _, file -> app.container.appUpdateManager.installApk(file) }
                )
            }

            composable(Screen.Support.route) {
                SupportScreen(onBack = { navController.popBackStack() })
            }

            if (BuildConfig.DEBUG) {
                composable(Screen.Debug.route) {
                    DebugScreen(onBack = { navController.popBackStack() })
                }
            }

            composable(Screen.Achievements.route) {
                val achievementsVm: AchievementsViewModel = viewModel(factory = AchievementsViewModel.factory(app))
                val achievements by achievementsVm.achievements.collectAsState()
                AchievementsScreen(
                    achievements = achievements,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Statistics.route) {
                val vm: StatisticsViewModel = viewModel(factory = StatisticsViewModel.factory(app))
                StatisticsScreen(viewModel = vm, onBack = { navController.popBackStack() })
            }

            composable(Screen.SavedVariants.route) {
                val variants by app.container.examVariantRepository
                    .observeVariants()
                    .collectAsState(initial = emptyList())
                SavedVariantsScreen(
                    variants = variants,
                    onOpenVariant = { variant -> navController.navigate(Screen.TestRun.createRoute(variant.id)) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TopicPicker.route) {
                val pickerVm: TopicPickerViewModel = viewModel(factory = TopicPickerViewModel.factory(app) { examType })
                val testsVm: TestsViewModel = viewModel(factory = TestsViewModel.factory(app) { examType })
                TopicPickerScreen(
                    pickerViewModel = pickerVm,
                    testsViewModel = testsVm,
                    onVariantReady = { variant -> navController.navigate(Screen.TestRun.createRoute(variant.id)) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                Screen.SubjectTopics.route,
                arguments = listOf(
                    navArgument("subjectId") { type = NavType.StringType },
                    navArgument("subjectName") { type = NavType.StringType }
                )
            ) { backStack ->
                val subjectId = backStack.arguments?.getString("subjectId") ?: return@composable
                val subjectNameEncoded = backStack.arguments?.getString("subjectName") ?: ""
                val subjectName = URLDecoder.decode(subjectNameEncoded, "UTF-8")
                val vm: SubjectTopicsViewModel = viewModel(
                    factory = SubjectTopicsViewModel.factory(app, subjectId) { examType }
                )
                SubjectTopicsScreen(
                    subjectName = subjectName,
                    viewModel = vm,
                    onVariantReady = { variant -> navController.navigate(Screen.TestRun.createRoute(variant.id)) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Screen.TheorySubjects.route) {
                val vm: TheorySubjectsViewModel = viewModel(factory = TheorySubjectsViewModel.factory(app) { examType })
                TheorySubjectsScreen(
                    viewModel = vm,
                    onOpenSubject = { subject ->
                        val encodedName = URLEncoder.encode(subject.name, "UTF-8")
                        navController.navigate(Screen.TheoryTopics.createRoute(subject.id, encodedName))
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                Screen.TheoryTopics.route,
                arguments = listOf(
                    navArgument("subjectId") { type = NavType.StringType },
                    navArgument("subjectName") { type = NavType.StringType }
                )
            ) { backStack ->
                val subjectId = backStack.arguments?.getString("subjectId") ?: return@composable
                val subjectName = URLDecoder.decode(backStack.arguments?.getString("subjectName") ?: "", "UTF-8")
                val vm: TheoryTopicsViewModel = viewModel(factory = TheoryTopicsViewModel.factory(app, subjectId))
                TheoryTopicsScreen(
                    subjectName = subjectName,
                    viewModel = vm,
                    onOpenTopic = { topic -> navController.navigate(Screen.TheoryDetail.createRoute(topic.id)) },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                Screen.TheoryDetail.route,
                arguments = listOf(navArgument("topicId") { type = NavType.StringType })
            ) { backStack ->
                val topicId = backStack.arguments?.getString("topicId") ?: return@composable
                val vm: TheoryDetailViewModel = viewModel(factory = TheoryDetailViewModel.factory(app, topicId))
                val scope = rememberCoroutineScope()
                TheoryDetailScreen(
                    viewModel = vm,
                    onPractice = {
                        scope.launch {
                            val questions = app.container.questionRepository.generateVariantForTopic(topicId, 10)
                            if (questions.isNotEmpty()) {
                                val variant = ru.examprep.examprep.domain.model.ExamVariant(
                                    id = java.util.UUID.randomUUID().toString(),
                                    examType = examType,
                                    createdAtMillis = System.currentTimeMillis(),
                                    questionIds = questions.map { it.id }
                                )
                                app.container.examVariantRepository.save(variant)
                                navController.navigate(Screen.TestRun.createRoute(variant.id))
                            }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                Screen.TestRun.route,
                arguments = listOf(navArgument("variantId") { type = NavType.StringType })
            ) { backStack ->
                val variantId = backStack.arguments?.getString("variantId") ?: return@composable
                val vm: TestRunViewModel = viewModel(factory = TestRunViewModel.factory(app, variantId))
                TestRunScreen(
                    viewModel = vm,
                    onFinished = { _, _ ->
                        navController.navigate(Screen.TestResult.createRoute(variantId)) {
                            popUpTo(Screen.TestRun.route) { inclusive = true }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                Screen.TestResult.route,
                arguments = listOf(navArgument("variantId") { type = NavType.StringType })
            ) { backStack ->
                val variantId = backStack.arguments?.getString("variantId") ?: return@composable
                val vm: TestResultViewModel = viewModel(factory = TestResultViewModel.factory(app, variantId))
                TestResultScreen(
                    viewModel = vm,
                    onDone = {
                        navController.navigate(Screen.Tests.route) {
                            popUpTo(Screen.Tests.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}
