package com.example.template.authentication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.template.app.ui.ui.viewModels.BaseState
import com.example.template.authentication.ui.viewModels.LogoutViewModel
import org.koin.compose.koinInject

@Composable
fun LogoutScreen(
    logoutViewModel: LogoutViewModel = koinInject<LogoutViewModel>(),
    onLoginNavigate: () -> Unit
) {
    val logoutState by logoutViewModel.logoutViewModelData.collectAsState()

    LaunchedEffect(logoutState) {
        println("LogoutScreen: ${logoutState.toString()}")
        if (
            logoutState.logoutState
                    is BaseState.Success<*>
        ) {
            onLoginNavigate()
        }

        if (
            logoutState.logoutState
                    is BaseState.Idle
        ) {

            logoutViewModel.logout()
        }
    }
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .background(color = Color.Black.copy(alpha = 0.3f))
            .fillMaxSize()
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.onPrimary
        )
    }

}

