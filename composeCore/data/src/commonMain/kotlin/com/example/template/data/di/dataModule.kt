package com.example.template.data.di

import com.example.template.data.infrastructure.dataSources.CreateSettingsLibrary
import com.example.template.data.infrastructure.dataSources.SettingsDataStore
import com.example.template.data.infrastructure.dataSources.SettingsDataStoreImpl
import org.koin.core.module.Module
import org.koin.dsl.module

val dataModule: Module = module {
    single<SettingsDataStore> {
        SettingsDataStoreImpl(
            createSettingsLibrary = get()
        )
    }

}

expect val dataTargetModule: Module