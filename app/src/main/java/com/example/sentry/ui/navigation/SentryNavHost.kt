package com.example.sentry.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sentry.ui.check.CheckScreen
import com.example.sentry.ui.detail.DetailScreen
import com.example.sentry.ui.history.HistoryScreen

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SentryApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        topBar = { TopAppBar(title = { Text(titleFor(currentRoute)) }) },
        bottomBar = {
            if (currentRoute != SentryDestinations.DETAIL_ROUTE) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == SentryDestinations.CHECK,
                        onClick = { navController.navigateTopLevel(SentryDestinations.CHECK) },
                        icon = { Icon(Icons.Default.Search, contentDescription = null) },
                        label = { Text("Check") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == SentryDestinations.HISTORY,
                        onClick = { navController.navigateTopLevel(SentryDestinations.HISTORY) },
                        icon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                        label = { Text("Historie") }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = SentryDestinations.CHECK,
            modifier = Modifier.padding(padding)
        ) {
            composable(SentryDestinations.CHECK) {
                CheckScreen(
                    onOpenDetail = { email ->
                        navController.navigate(SentryDestinations.detail(email))
                    }
                )
            }
            composable(SentryDestinations.HISTORY) {
                HistoryScreen(
                    onOpenDetail = { email ->
                        navController.navigate(SentryDestinations.detail(email))
                    }
                )
            }
            composable(
                route = SentryDestinations.DETAIL_ROUTE,
                arguments = listOf(navArgument("email") { type = NavType.StringType })
            ) { entry ->
                val email = entry.arguments?.getString("email").orEmpty()
                DetailScreen(email = email)
            }
        }
    }
}

private fun titleFor(route: String?): String = when (route) {
    SentryDestinations.CHECK -> "Sentry"
    SentryDestinations.HISTORY -> "Historie"
    SentryDestinations.DETAIL_ROUTE -> "Details"
    else -> "Sentry"
}

private fun androidx.navigation.NavController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
