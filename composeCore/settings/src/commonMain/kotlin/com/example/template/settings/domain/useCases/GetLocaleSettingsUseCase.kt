package com.example.template.settings.domain.useCases

import com.example.template.settings.domain.entities.LocaleSettings
import com.example.template.settings.domain.ports.LocaleSettingsRepository


class GetLocaleSettingsUseCase(
    private val repository: LocaleSettingsRepository
) {
    fun execute(): LocaleSettings {
        return this.repository.getLanguage()
    }
}