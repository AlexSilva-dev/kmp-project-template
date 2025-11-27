package com.example.template.settings.infrastructure.services

import com.example.template.settings.domain.entities.LocaleSettings
import com.example.template.settings.infrastructure.dtos.LocaleSettingsDto
import com.example.template.settings.infrastructure.dtos.mappers.toDto
import java.util.Locale

actual fun LocaleSettingsService.setLanguage(localeSettings: LocaleSettings) {
    val localeNew = if (localeSettings.country.isNullOrEmpty())
        Locale.of(localeSettings.language)
    else Locale.of(localeSettings.language, localeSettings.country)

    // Setting the default locale
    Locale.setDefault(localeNew)
    this.settingsDataStore.save<LocaleSettingsDto>(
        key = "language",
        serializer = LocaleSettingsDto.serializer(),
        value = localeSettings.toDto(),
    )

}
