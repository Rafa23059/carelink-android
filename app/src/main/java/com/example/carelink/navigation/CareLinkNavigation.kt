package com.example.carelink.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.carelink.data.CareLinkDatabaseHelper
import com.example.carelink.data.CareLinkDatabaseHelper.Companion.ROLE_COORDINATOR
import com.example.carelink.data.CareLinkDatabaseHelper.Companion.ROLE_RESIDENT
import com.example.carelink.data.CareLinkDatabaseHelper.Companion.ROLE_REVIEWER
import com.example.carelink.data.CareLinkDatabaseHelper.Companion.ROLE_WORKER
import com.example.carelink.data.SessionManager
import com.example.carelink.screens.CoordinatorDashboard
import com.example.carelink.screens.LoginScreen
import com.example.carelink.screens.ResidentDashboard
import com.example.carelink.screens.ReviewerDashboard
import com.example.carelink.screens.WorkerDashboard

object Destinations {
    const val LOGIN = "login"
    const val RESIDENT = "resident"
    const val COORDINATOR = "coordinator"
    const val WORKER = "worker"
    const val REVIEWER = "reviewer"
}

@Composable
fun CareLinkNavigation(database: CareLinkDatabaseHelper, session: SessionManager) {// Sets the navigation and sends users to the correct page based on role
    val navController = rememberNavController()
    val startDestination = if (session.isLoggedIn()) routeForRole(session.role()) else Destinations.LOGIN

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Destinations.LOGIN) {
            LoginScreen(database, session) { role ->
                navController.navigate(routeForRole(role)) {
                    popUpTo(Destinations.LOGIN) { inclusive = true }
                }
            }
        }
        composable(Destinations.RESIDENT) { ResidentDashboard(database, session, navController) }
        composable(Destinations.COORDINATOR) { CoordinatorDashboard(database, session, navController) }
        composable(Destinations.WORKER) { WorkerDashboard(database, session, navController) }
        composable(Destinations.REVIEWER) { ReviewerDashboard(database, session, navController) }
    }
}

fun logout(session: SessionManager, navController: NavHostController) {
    session.clearSession()
    navController.navigate(Destinations.LOGIN) { popUpTo(0) }
}

fun routeForRole(role: String): String = when (role) { // Returns the correct screen route for each user
    ROLE_RESIDENT -> Destinations.RESIDENT
    ROLE_COORDINATOR -> Destinations.COORDINATOR
    ROLE_WORKER -> Destinations.WORKER
    ROLE_REVIEWER -> Destinations.REVIEWER
    else -> Destinations.LOGIN
}
