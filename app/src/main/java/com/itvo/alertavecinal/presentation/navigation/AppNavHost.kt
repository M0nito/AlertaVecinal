package com.itvo.alertavecinal.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.itvo.alertavecinal.presentation.auth.AuthScreen
import com.itvo.alertavecinal.presentation.components.PlaceholderScreen
import com.itvo.alertavecinal.presentation.map.MapScreen
import com.itvo.alertavecinal.presentation.settings.SettingsScreen
import com.itvo.alertavecinal.presentation.newreport.NewReportScreen

/**
 * Grafo de navegación. Si la sesión cambia (inicio o cierre),
 * se redirige automáticamente al mapa o al login.
 */
@Composable
fun AppNavHost(
    isLoggedIn: Boolean,
    navController: NavHostController = rememberNavController()
) {
    val startDestination: Any = remember { if (isLoggedIn) MapRoute else AuthRoute }

    LaunchedEffect(isLoggedIn) {
        val onAuthScreen = navController.currentDestination?.hasRoute<AuthRoute>() == true
        if (isLoggedIn && onAuthScreen) navController.navigateClearingBackStack(MapRoute)
        if (!isLoggedIn && !onAuthScreen) navController.navigateClearingBackStack(AuthRoute)
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable<AuthRoute> {
            AuthScreen()
        }
        composable<MapRoute> {
            MapScreen(
                onOpenSettings = { navController.navigate(SettingsRoute) },
                onNewReport = { navController.navigate(NewReportRoute) },
                onOpenDetail = { id -> navController.navigate(DetailRoute(id)) }
            )
        }
        composable<NewReportRoute> {
            NewReportScreen(
                onBack = { navController.popBackStack() },
                onCreated = { navController.popBackStack() }
            )
        }
        composable<DetailRoute> {
            PlaceholderScreen(
                title = "Detalle del reporte",
                actionLabel = "Regresar",
                onAction = { navController.popBackStack() }
            )
        }
        composable<SettingsRoute> {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}

private fun NavHostController.navigateClearingBackStack(route: Any) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}