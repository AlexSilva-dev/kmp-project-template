package com.example.template.ui.di

import com.example.template.settings.domain.useCases.GetLocaleSettingsUseCase
import com.example.template.settings.domain.useCases.SetLocaleSettingsUseCase
import com.example.template.ui.ui.viewModels.AppViewModel
import org.koin.core.module.Module
import org.koin.dsl.module
import org.koin.core.module.dsl.viewModel

val uiModule: Module = module {
    viewModel {
        AppViewModel(
            setLocaleSettingsUseCase = get(),
            getLocaleSettingsUseCase = get(),
        )
    }

    single {
        SetLocaleSettingsUseCase(repository = get())
    }

    single {
        GetLocaleSettingsUseCase(repository = get())
    }
}