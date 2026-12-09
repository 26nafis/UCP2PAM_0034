package com.example.ternakku.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.AppContainer
import com.example.ternakku.ui.screens.HewanDetailScreen
import com.example.ternakku.ui.screens.HewanFormScreen
import com.example.ternakku.ui.screens.HomeScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanDetailViewModel
import com.example.ternakku.ui.viewmodel.HewanFormViewModel
import com.example.ternakku.ui.viewmodel.HewanListViewModel
import com.example.ternakku.ui.viewmodel.ViewModelFactory

@Composable
fun AppNavGraph(
    container: AppContainer,
    navController: NavHostController = rememberNavController()
) {
    val factory = ViewModelFactory(container)
    val startDestination = if (container.sessionManager.session.value.isLoggedIn) {
        Screen.Home.route
    } else {
        Screen.Login.route
    }

    val navigateToLoginClearStack = {
        navController.navigate(Screen.Login.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.Login.route) {
            val authViewModel: AuthViewModel = viewModel(factory = factory)
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            val authViewModel: AuthViewModel = viewModel(factory = factory)
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Home.route) { backStackEntry ->
            val listViewModel: HewanListViewModel = viewModel(factory = factory)

            // Sinkronisasi otomatis saat kembali dari layar Form atau Detail
            val shouldRefresh = backStackEntry.savedStateHandle
                .getStateFlow("refresh_hewan", false)
            LaunchedEffect(Unit) {
                shouldRefresh.collect { needRefresh ->
                    if (needRefresh) {
                        listViewModel.loadHewan()
                        backStackEntry.savedStateHandle["refresh_hewan"] = false
                    }
                }
            }

            HomeScreen(
                viewModel = listViewModel,
                onAddClick = {
                    navController.navigate(Screen.Form.createRoute())
                },
                onItemClick = { hewanId ->
                    navController.navigate(Screen.Detail.createRoute(hewanId))
                },
                onEditClick = { hewanId ->
                    navController.navigate(Screen.Form.createRoute(hewanId))
                },
                onSessionExpired = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("hewanId") { type = NavType.IntType })
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId") ?: return@composable
            val detailViewModel: HewanDetailViewModel = viewModel(factory = factory)

            val shouldRefresh = backStackEntry.savedStateHandle
                .getStateFlow("refresh_detail", false)
            LaunchedEffect(Unit) {
                shouldRefresh.collect { needRefresh ->
                    if (needRefresh) {
                        detailViewModel.loadDetail(hewanId)
                        backStackEntry.savedStateHandle["refresh_detail"] = false
                    }
                }
            }

            HewanDetailScreen(
                hewanId = hewanId,
                viewModel = detailViewModel,
                onNavigateBack = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_hewan", true)
                    navController.popBackStack()
                },
                onEditClick = { id ->
                    navController.navigate(Screen.Form.createRoute(id))
                },
                onDeleted = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_hewan", true)
                    navController.popBackStack()
                },
                onSessionExpired = navigateToLoginClearStack
            )
        }

        composable(
            route = Screen.Form.route,
            arguments = listOf(
                navArgument("hewanId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { backStackEntry ->
            val rawId = backStackEntry.arguments?.getInt("hewanId") ?: -1
            val hewanId = if (rawId > 0) rawId else null
            val formViewModel: HewanFormViewModel = viewModel(factory = factory)

            HewanFormScreen(
                hewanId = hewanId,
                viewModel = formViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSaved = {
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_hewan", true)
                    navController.previousBackStackEntry
                        ?.savedStateHandle
                        ?.set("refresh_detail", true)
                    navController.popBackStack()
                },
                onSessionExpired = navigateToLoginClearStack
            )
        }
    }
}
