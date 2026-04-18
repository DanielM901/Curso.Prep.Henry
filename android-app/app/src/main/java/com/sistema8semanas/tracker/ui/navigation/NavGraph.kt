package com.sistema8semanas.tracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Weeks : Screen("weeks")
    object WeekDetail : Screen("week_detail/{weekNum}") {
        fun createRoute(weekNum: Int) = "week_detail/$weekNum"
    }
    object DailyWorkflow : Screen("daily_workflow")
    object Metrics : Screen("metrics")
    object Prompts : Screen("prompts")
    object Audit : Screen("audit")
    object KnowledgeBase : Screen("knowledge_base")
}

data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Home, "Inicio", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavItem(Screen.Weeks, "Semanas", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
    BottomNavItem(Screen.DailyWorkflow, "Hoy", Icons.Filled.CheckCircle, Icons.Outlined.CheckCircle),
    BottomNavItem(Screen.Metrics, "Métricas", Icons.Filled.BarChart, Icons.Outlined.BarChart),
    BottomNavItem(Screen.Prompts, "Prompts", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome)
)
