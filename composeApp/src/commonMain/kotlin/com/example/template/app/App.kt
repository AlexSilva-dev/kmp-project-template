package com.example.template.app

import androidx.compose.runtime.*
import com.example.template.app.navigation.AppNavigation
import org.koin.compose.koinInject
import com.example.template.ui.ui.viewModels.AppViewModel

@Composable
fun App() {
    val appViewModel: AppViewModel = koinInject<AppViewModel>()
    AppNavigation()
}

