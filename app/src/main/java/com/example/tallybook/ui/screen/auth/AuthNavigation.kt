package com.example.tallybook.ui.screen.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.tallybook.ui.viewmodel.AuthViewModel

private object AuthRoute {
    const val SIGN_IN = "sign-in"
    const val SIGN_UP = "sign-up"
}

@Composable
fun AuthNavigation(
    navController: NavHostController = rememberNavController(),
    viewModel: AuthViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(navController = navController, startDestination = AuthRoute.SIGN_IN) {
        composable(AuthRoute.SIGN_IN) {
            AuthScreen(
                isRegistration = false,
                state = state,
                onEmailChanged = viewModel::onEmailChanged,
                onPasswordChanged = viewModel::onPasswordChanged,
                onDisplayNameChanged = viewModel::onDisplayNameChanged,
                onSubmit = { viewModel.submit(isRegistration = false) },
                onSwitchMode = {
                    viewModel.clearFeedback()
                    navController.navigate(AuthRoute.SIGN_UP)
                }
            )
        }
        composable(AuthRoute.SIGN_UP) {
            AuthScreen(
                isRegistration = true,
                state = state,
                onEmailChanged = viewModel::onEmailChanged,
                onPasswordChanged = viewModel::onPasswordChanged,
                onDisplayNameChanged = viewModel::onDisplayNameChanged,
                onSubmit = { viewModel.submit(isRegistration = true) },
                onSwitchMode = {
                    viewModel.clearFeedback()
                    navController.popBackStack()
                }
            )
        }
    }
}
