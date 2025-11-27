package com.example.template.settings.infrastructure.dtos

import kotlinx.serialization.Serializable

@Serializable
enum class LocaleSettingsDto(
    val language: String,
    val country: String? = null
) {
    English(language = "en"),
    PortugueseBrazil(language = "pt", country = "BR")
}