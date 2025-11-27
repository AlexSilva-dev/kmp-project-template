package com.example.template.data.infrastructure.dataSources

import com.russhwolf.settings.Settings

expect class CreateSettingsLibrary {
    fun execute(): Settings
}