package com.example.template.authentication.di

import com.example.template.authentication.ui.viewModels.GoogleAuthHandlerViewModelImpl
import org.koin.core.module.Module
import org.koin.dsl.module

actual val authenticationTargetModule: Module
    get() = module {
        single {
            GoogleAuthHandlerViewModelImpl(
                nativeGoogleSignInProvider = get()
            )
        }
    }