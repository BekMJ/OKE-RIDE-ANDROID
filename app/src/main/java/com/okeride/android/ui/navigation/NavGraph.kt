package com.okeride.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.google.firebase.auth.ktx.auth
import com.google.firebase.ktx.Firebase
import com.okeride.android.ui.MainScreen
import com.okeride.android.ui.screens.LoginScreen
import com.okeride.android.ui.screens.MapScreen
import com.okeride.android.ui.screens.ScannerScreen
import com.okeride.android.ui.screens.SignUpScreen
import com.okeride.android.viewmodel.AuthViewModel
import com.okeride.android.viewmodel.AuthState

object Routes {
    const val AUTH_GATE = "auth_gate"
    const val LOGIN = "login"
    const val SIGN_UP = "sign_up"
    const val MAIN = "main"
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val MAP = "map" // legacy
    const val SCANNER = "scanner"
}

@Composable
fun AppNavGraph(navController: NavHostController) {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory())

    NavHost(navController = navController, startDestination = Routes.AUTH_GATE) {
        composable(Routes.AUTH_GATE) {
            val authState by authViewModel.authState.collectAsState()
            when (authState) {
                is AuthState.Authenticated -> {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.AUTH_GATE) { inclusive = true }
                    }
                }
                is AuthState.Unauthenticated, is AuthState.Error -> {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(Routes.AUTH_GATE) { inclusive = true }
                    }
                }
                is AuthState.Loading -> { }
            }
        }

        composable(Routes.LOGIN) {
            val authState by authViewModel.authState.collectAsState()
            var error: String? = null
            var isLoading = false

            LaunchedEffect(authState) {
                if (authState is AuthState.Authenticated) {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            }

            when (val state = authState) {
                is AuthState.Error -> error = state.message
                is AuthState.Loading -> isLoading = true
                else -> { }
            }

            LoginScreen(
                onLoginClick = { email, password -> authViewModel.signIn(email, password) },
                onNavigateToSignUp = { navController.navigate(Routes.SIGN_UP) },
                isLoading = isLoading,
                error = error
            )
        }

        composable(Routes.SIGN_UP) {
            val authState by authViewModel.authState.collectAsState()
            var error: String? = null
            var isLoading = false

            LaunchedEffect(authState) {
                if (authState is AuthState.Authenticated) {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(Routes.SIGN_UP) { inclusive = true }
                    }
                }
            }

            when (val state = authState) {
                is AuthState.Error -> error = state.message
                is AuthState.Loading -> isLoading = true
                else -> { }
            }

            SignUpScreen(
                onSignUpClick = { email, password -> authViewModel.signUp(email, password) },
                onNavigateToLogin = { navController.popBackStack() },
                isLoading = isLoading,
                error = error
            )
        }

        composable(Routes.MAIN) {
            MainScreen(onScanClick = { navController.navigate(Routes.SCANNER) })
        }

        composable(Routes.SCANNER) {
            ScannerScreen(onBack = { navController.popBackStack() })
        }
    }
}

class AuthViewModelFactory : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AuthViewModel(Firebase.auth) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
