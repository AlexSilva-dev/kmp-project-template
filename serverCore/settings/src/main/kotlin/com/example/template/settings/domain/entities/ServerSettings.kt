package com.example.template.settings.domain.entities

data class ServerSettings(
    val isDevelopment: Boolean,
    val serverPort: Int
)