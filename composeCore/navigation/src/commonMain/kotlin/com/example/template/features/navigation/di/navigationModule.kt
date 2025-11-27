package com.example.template.features.navigation.di

import com.example.template.features.navigation.AppNavControllerHolder
import com.example.template.features.navigation.AuthNavigationHandler
import com.example.template.features.navigation.CommonNavControllerAuthHandler
import com.example.template.features.navigation.NavControllerHolder
import org.koin.dsl.module

val navigationModule = module {

    // Navigation Handlers
    single<NavControllerHolder> { AppNavControllerHolder() }

    factory<AuthNavigationHandler> {
        val holder = get<NavControllerHolder>()
        val currentNavController = holder.navController
        if (currentNavController != null) {
            CommonNavControllerAuthHandler(currentNavController)
        } else {
            error("NavController not yet available in NavControllerHolder for AuthNavigationHandler")
        }
    }
}