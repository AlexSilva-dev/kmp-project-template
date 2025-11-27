package com.example.template.settings.domain.entities

data class DatabaseConfig(
    val driver: String?,
    val url: String?,
    val user: String?,
    val password: String?
)