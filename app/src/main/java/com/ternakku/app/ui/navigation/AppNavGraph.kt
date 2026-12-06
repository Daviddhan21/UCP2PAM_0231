package com.ternakku.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.ternakku.app.data.local.TokenManager
import com.ternakku.app.data.repository.AuthRepository
import com.ternakku.app.data.repository.KatalogRepository
import com.ternakku.app.ui.auth.AuthViewModel
import com.ternakku.app.ui.auth.LoginScreen
import com.ternakku.app.ui.auth.RegisterScreen
import com.ternakku.app.ui.katalog.KatalogDetailScreen
import com.ternakku.app.ui.katalog.KatalogFormScreen
import com.ternakku.app.ui.katalog.KatalogListScreen
import com.ternakku.app.ui.katalog.KatalogViewModel

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object KatalogList : Screen("katalog_list")
    data object KatalogDetail : Screen("katalog_detail/{id}") {
        fun createRoute(id: Int) = "katalog_detail/$id"
    }
    data object KatalogForm : Screen("katalog_form?id={id}") {
        fun createRoute(id: Int? = null) = if (id == null) "katalog_form" else "katalog_form?id=$id"
    }
}

@Composable
fun AppNavGraph(
    tokenManager: TokenManager,
    authRepository: AuthRepository,
    katalogRepository: KatalogRepository
) {
    val navController = rememberNavController()
    val startDestination = if (tokenManager.isLoggedIn()) Screen.KatalogList.route else Screen.Login.route

    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModel.Factory(authRepository))
    val katalogViewModel: KatalogViewModel = viewModel(
        factory = KatalogViewModel.Factory(katalogRepository, authRepository)
    )

    val navigateToLoginClearStack: () -> Unit = {
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.KatalogList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onBackToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.KatalogList.route) {
            KatalogListScreen(
                viewModel = katalogViewModel,
                onAddClick = {
                    navController.navigate(Screen.KatalogForm.createRoute())
                },
                onItemClick = { id ->
                    navController.navigate(Screen.KatalogDetail.createRoute(id))
                },
                onEditClick = { id ->
                    navController.navigate(Screen.KatalogForm.createRoute(id))
                },
                onLogout = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.KatalogDetail.route,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id") ?: 0
            KatalogDetailScreen(
                katalogId = id,
                viewModel = katalogViewModel,
                onBack = { navController.popBackStack() },
                onEdit = { editId -> navController.navigate(Screen.KatalogForm.createRoute(editId)) },
                onUnauthorized = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.KatalogForm.route,
            arguments = listOf(navArgument("id") {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("id") ?: -1
            val editId = if (rawId == -1) null else rawId
            KatalogFormScreen(
                editId = editId,
                viewModel = katalogViewModel,
                onBack = { navController.popBackStack() },
                onUnauthorized = navigateToLoginClearStack
            )
        }
    }
}
