package com.example.template.authentication.di

import com.example.template.authentication.domain.client.NativeGoogleSignInProvider
import com.example.template.authentication.ui.viewModels.NativeGoogleSignInProviderImpl
import org.koin.core.module.Module
import org.koin.dsl.module

val authenticationTargetModuleInComposeApp: Module = module {
    single<NativeGoogleSignInProvider> {
        NativeGoogleSignInProviderImpl()
    }
}