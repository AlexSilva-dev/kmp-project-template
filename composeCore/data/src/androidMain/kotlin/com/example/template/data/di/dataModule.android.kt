package com.example.template.data.di

import com.example.template.data.infrastructure.dataSources.CreateSettingsLibrary
import org.koin.core.module.Module
import org.koin.dsl.module

actual val dataTargetModule: Module
    get() = module {
        single {
            CreateSettingsLibrary(
                context = get()
            )
        }
    }