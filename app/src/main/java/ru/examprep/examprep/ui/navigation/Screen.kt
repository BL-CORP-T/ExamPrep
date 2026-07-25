package ru.examprep.examprep.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Study : Screen("study")
    data object Tests : Screen("tests")
    data object Progress : Screen("progress")
    data object Profile : Screen("profile")
    data object Settings : Screen("settings")
    data object Achievements : Screen("achievements")
    data object Statistics : Screen("statistics")
    data object Debug : Screen("debug")
    data object Support : Screen("support")
    data object SavedVariants : Screen("saved_variants")
    data object TopicPicker : Screen("topic_picker")
    data object SubjectTopics : Screen("subject_topics/{subjectId}/{subjectName}") {
        fun createRoute(subjectId: String, subjectName: String) = "subject_topics/$subjectId/$subjectName"
    }
    data object TheorySubjects : Screen("theory_subjects")
    data object TheoryTopics : Screen("theory_topics/{subjectId}/{subjectName}") {
        fun createRoute(subjectId: String, subjectName: String) = "theory_topics/$subjectId/$subjectName"
    }
    data object TheoryDetail : Screen("theory_detail/{topicId}") {
        fun createRoute(topicId: String) = "theory_detail/$topicId"
    }
    data object TestRun : Screen("test_run/{variantId}") {
        fun createRoute(variantId: String) = "test_run/$variantId"
    }
    data object TestResult : Screen("test_result/{variantId}") {
        fun createRoute(variantId: String) = "test_result/$variantId"
    }
}

data class BottomNavItem(val screen: Screen, val label: String)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Study, "Учёба"),
    BottomNavItem(Screen.Tests, "Тесты"),
    BottomNavItem(Screen.Progress, "Прогресс"),
    BottomNavItem(Screen.Profile, "Профиль")
)
