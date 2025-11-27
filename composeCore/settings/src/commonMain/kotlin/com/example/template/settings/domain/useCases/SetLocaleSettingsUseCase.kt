package com.example.template.settings.domain.useCases

import com.example.template.settings.domain.entities.LocaleSettings
import com.example.template.settings.domain.ports.LocaleSettingsRepository


class SetLocaleSettingsUseCase(
    private val repository: LocaleSettingsRepository
) {
    fun execute(localeSettings: LocaleSettings) {
        this.repository.setLanguage(localeSettings)
    }

    fun execute() {
        val localeSettings: LocaleSettings = this.repository.getLanguage()
        this.repository.setLanguage(
            localeSettings = localeSettings
        )
    }
}