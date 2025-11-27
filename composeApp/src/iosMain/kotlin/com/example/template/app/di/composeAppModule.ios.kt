package com.example.template.app.di

import com.example.template.authentication.di.authenticationTargetModuleInComposeApp
import org.koin.core.module.Module
import org.koin.dsl.module

actual val composeAppTargetModule: Module
    get() = module {
        authenticationTargetModuleInComposeApp
    }