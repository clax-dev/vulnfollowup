package com.intermodular.vulnfollowup.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.intermodular.vulnfollowup.android.data.SessionManager
import com.intermodular.vulnfollowup.android.data.VulnerabilityRepository
import com.intermodular.vulnfollowup.android.ui.detail.VulnerabilityDetailScreen
import com.intermodular.vulnfollowup.android.ui.detail.VulnerabilityDetailViewModel
import com.intermodular.vulnfollowup.android.ui.list.VulnerabilityListScreen
import com.intermodular.vulnfollowup.android.ui.list.VulnerabilityListViewModel
import com.intermodular.vulnfollowup.android.ui.login.LoginScreen
import com.intermodular.vulnfollowup.android.ui.login.LoginViewModel

private object Routes {
    const val LOGIN = "login"
    const val LIST = "vulnerabilities"
    const val DETAIL = "vulnerabilities/{id}"
    fun detail(id: Long) = "vulnerabilities/$id"
}

@Composable
fun AppNavigation(repository: VulnerabilityRepository, session: SessionManager) {
    val navController = rememberNavController()
    // Si todavía hay un token válido guardado, se salta el login
    val start = if (session.isLoggedIn()) Routes.LIST else Routes.LOGIN

    NavHost(navController = navController, startDestination = start) {

        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = viewModel { LoginViewModel(repository) },
                onLoggedIn = {
                    navController.navigate(Routes.LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.LIST) {
            VulnerabilityListScreen(
                viewModel = viewModel { VulnerabilityListViewModel(repository) },
                username = session.username,
                role = session.role,
                onOpen = { id -> navController.navigate(Routes.detail(id)) },
                onLogout = { navController.goToLogin() }
            )
        }

        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: 0L
            VulnerabilityDetailScreen(
                viewModel = viewModel { VulnerabilityDetailViewModel(repository, id) },
                onBack = { navController.popBackStack() },
                onSessionExpired = { navController.goToLogin() }
            )
        }
    }
}

// Vuelve al login borrando todo el historial, para que "atrás" no regrese a pantallas sin sesión
private fun NavHostController.goToLogin() {
    navigate(Routes.LOGIN) {
        popUpTo(graph.id) { inclusive = true }
    }
}
