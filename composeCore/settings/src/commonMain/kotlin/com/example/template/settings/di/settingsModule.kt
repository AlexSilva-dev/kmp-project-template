package com.example.template.settings.di

import com.example.template.settings.BuildKonfig
import com.example.template.settings.domain.entities.AppConfig
import com.example.template.settings.domain.ports.LocaleSettingsRepository
import com.example.template.settings.domain.useCases.GetLocaleSettingsUseCase
import com.example.template.settings.domain.useCases.SetLocaleSettingsUseCase
import com.example.template.settings.infrastructure.repositories.LocaleSettingsRepositoryImpl
import com.example.template.settings.infrastructure.services.LocaleSettingsService
import org.koin.dsl.module
import org.koin.core.module.Module
import org.koin.core.module.dsl.singleOf

val settingsModule: Module = module {
    singleOf(::GetLocaleSettingsUseCase)
    singleOf(::SetLocaleSettingsUseCase)
    single<LocaleSettingsRepository> {
        LocaleSettingsRepositoryImpl(
            localeSettingsService = get()
        )
    }

    single {
        LocaleSettingsService(
            settingsDataStore = get()
        )
    }

    single {
        AppConfig(
            serverPort = BuildKonfig.SERVER_PORT.toInt(),
            serverHost = BuildKonfig.SERVER_HOST,
            serverProtocol = BuildKonfig.SERVER_PROTOCOL,
            googleAuthClientId = BuildKonfig.GOOGLE_AUTH_CLIENT_ID,
            deeplinkBasePath = BuildKonfig.DEEPLINK_BASEPATH,
            supabaseUrl = BuildKonfig.SUPABASE_URL,
            supabaseKey = BuildKonfig.SUPABASE_KEY
        )
    }
}