package com.example.template.authentication.di

import com.example.template.authentication.domain.entities.configurePlatform
import com.example.template.authentication.domain.ports.AuthenticationRepository
import com.example.template.authentication.domain.useCases.LogoutUseCase
import com.example.template.authentication.domain.useCases.SignInWithEmailUseCase
import com.example.template.authentication.domain.useCases.SignUpWithEmailUseCase
import com.example.template.authentication.infrastructure.dataSources.AuthenticationDataSource
import com.example.template.authentication.infrastructure.dataSources.remote.AuthenticationDataSourceRemote
import com.example.template.authentication.infrastructure.repositories.AuthenticationRepositoryImpl
import com.example.template.authentication.ui.viewModels.SignInViewModel
import com.example.template.authentication.ui.viewModels.LogoutViewModel
import com.example.template.authentication.ui.viewModels.SignUpWithEmailViewModel
import com.example.template.network.domain.entities.SupabaseAuthConfigPlatform
import org.koin.core.module.Module
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module



val authenticationModule = module {

    // ViewModels
    viewModel {
        SignUpWithEmailViewModel(signUpWithEmailUseCase = get())
    }
    viewModel {
        SignInViewModel(
            signInWithEmailUseCase = get()
        )
    }
    viewModel {
        LogoutViewModel(logoutUseCase = get())
    }

    // UseCases
    single {
        SignUpWithEmailUseCase(authenticationRepository = get())
    }
    single {
        SignInWithEmailUseCase(authenticationRepository = get())
    }
    single {
        LogoutUseCase(authenticationRepository = get())
    }

    // Repositories
    single<SupabaseAuthConfigPlatform> {
        {
            configurePlatform()
        }
    }

    single<AuthenticationRepository> {
        AuthenticationRepositoryImpl(
            authenticationDataSource = get()
        )
    }

    // DataSources

    single<AuthenticationDataSource> {
        AuthenticationDataSourceRemote(
            supabaseClient = get()
        )
    }
}
expect val authenticationTargetModule: Module