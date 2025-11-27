package com.example.template.settings.domain.ports

import com.example.template.settings.domain.entities.LocaleSettings


interface LocaleSettingsRepository {
    fun setLanguage(localeSettings: LocaleSettings)
    fun getLanguage(): LocaleSettings

}