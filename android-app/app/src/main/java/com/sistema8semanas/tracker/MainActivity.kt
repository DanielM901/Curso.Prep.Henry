package com.sistema8semanas.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.sistema8semanas.tracker.ui.navigation.*
import com.sistema8semanas.tracker.ui.screens.*
import com.sistema8semanas.tracker.ui.theme.*
import com.sistema8semanas.tracker.viewmodel.AppViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Sistema8SemanasTheme {
                AppNavHost()
            }
        }
    }
}

@Composable
private fun AppNavHost() {
    val vm: AppViewModel = viewModel()
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = bottomNavItems.any { it.screen.route == currentRoute }

    Scaffold(
        containerColor = NavyDark,
        bottomBar = {
            if (showBottomBar) {
                AppBottomBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    vm = vm,
                    onNavigateToWeek = { weekNum ->
                        navController.navigate(Screen.WeekDetail.createRoute(weekNum))
                    },
                    onNavigateToWorkflow = {
                        navController.navigate(Screen.DailyWorkflow.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToMetrics = {
                        navController.navigate(Screen.Metrics.route) {
                            launchSingleTop = true
                        }
                    },
                    onNavigateToAudit = {
                        navController.navigate(Screen.Audit.route)
                    }
                )
            }

            composable(Screen.Weeks.route) {
                WeeksScreen(
                    vm = vm,
                    onWeekClick = { weekNum ->
                        navController.navigate(Screen.WeekDetail.createRoute(weekNum))
                    }
                )
            }

            composable(
                route = Screen.WeekDetail.route,
                arguments = listOf(navArgument("weekNum") { type = NavType.IntType })
            ) { backStackEntry ->
                val weekNum = backStackEntry.arguments?.getInt("weekNum") ?: 1
                WeekDetailScreen(
                    weekNum = weekNum,
                    vm = vm,
                    onBack = { navController.popBackStack() },
                    onNavigateToAudit = {
                        navController.navigate(Screen.Audit.route)
                    },
                    onNavigateToPrompts = {
                        navController.navigate(Screen.Prompts.route) {
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.DailyWorkflow.route) {
                DailyWorkflowScreen(vm = vm)
            }

            composable(Screen.Metrics.route) {
                MetricsScreen(vm = vm)
            }

            composable(Screen.Prompts.route) {
                PromptsScreen()
            }

            composable(Screen.Audit.route) {
                AuditScreen(vm = vm)
            }

            composable(Screen.KnowledgeBase.route) {
                KnowledgeBaseScreen(vm = vm)
            }
        }
    }
}

@Composable
private fun AppBottomBar(currentRoute: String?, onNavigate: (String) -> Unit) {
    NavigationBar(
        containerColor = NavyMedium,
        tonalElevation = 0.dp,
        modifier = Modifier
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
    ) {
        bottomNavItems.forEach { item ->
            val selected = currentRoute == item.screen.route
            NavigationBarItem(
                selected = selected,
                onClick = { onNavigate(item.screen.route) },
                icon = {
                    Icon(
                        imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(
                        item.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = BluePrimary,
                    selectedTextColor = BluePrimary,
                    unselectedIconColor = TextMuted,
                    unselectedTextColor = TextMuted,
                    indicatorColor = BluePrimary.copy(alpha = 0.15f)
                )
            )
        }
    }
}
