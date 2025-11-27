package com.example.template.settings.infrastructure.dtos.mappers

import com.example.template.settings.domain.entities.LocaleSettings
import com.example.template.settings.infrastructure.dtos.LocaleSettingsDto


fun LocaleSettings.toDto(): LocaleSettingsDto {
    return when (this) {
        LocaleSettings.English -> LocaleSettingsDto.English
        LocaleSettings.PortugueseBrazil -> LocaleSettingsDto.PortugueseBrazil

        else -> {
            LocaleSettingsDto.English
        }
    }
}

fun LocaleSettingsDto.toDomain(): LocaleSettings {
    return when (this) {
        LocaleSettingsDto.English -> LocaleSettings.English
        LocaleSettingsDto.PortugueseBrazil -> LocaleSettings.PortugueseBrazil
    }
}