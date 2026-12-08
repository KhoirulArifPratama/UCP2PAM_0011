package com.example.ternakku.ui.navigation

import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.di.ServiceLocator
import com.example.ternakku.ui.screens.detail.DetailScreen
import com.example.ternakku.ui.screens.form.FormScreen
import com.example.ternakku.ui.screens.katalog.KatalogScreen
import com.example.ternakku.ui.screens.login.LoginScreen
import com.example.ternakku.ui.screens.register.RegisterScreen

/**
 * Navigation Compose:
 * - start destination ditentukan status login (lihat TernakKuApp)
 * - setelah login/logout back stack dibersihkan supaya tombol back tidak
 *   mengembalikan user ke layar yang sudah tidak relevan
 */
@Composable
fun AppNavHost(
    startDestination: String,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Token kadaluwarsa / ditolak backend -> otomatis kembali ke Login.
    LaunchedEffect(Unit) {
        ServiceLocator.tokenManager.sessionExpired.collect {
            Toast.makeText(
                context,
                "Sesi Anda berakhir. Silakan login kembali.",
                Toast.LENGTH_LONG
            ).show()
            navController.navigate(Routes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.KATALOG) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(Routes.KATALOG) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.KATALOG) {
            KatalogScreen(
                onItemClick = { hewan -> navController.navigate(Routes.detail(hewan.id)) },
                onAddClick = { navController.navigate(Routes.form()) },
                onLoggedOut = {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.ARG_ID) ?: return@composable
            DetailScreen(
                hewanId = id,
                onBack = { navController.popBackStack() },
                onEdit = { hewanId -> navController.navigate(Routes.form(hewanId)) },
                onDeleted = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.FORM,
            arguments = listOf(
                navArgument(Routes.ARG_ID) {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.ARG_ID)?.takeIf { it > 0 }
            FormScreen(
                hewanId = id,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() }
            )
        }
    }
}
