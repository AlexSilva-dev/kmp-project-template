package com.example.template.settings.domain.entities

data class AppConfig(
    val serverPort: Int,
    val serverHost: String,
    val serverProtocol: String,
    val googleAuthClientId: String,
    val deeplinkBasePath: String,
    val supabaseUrl: String,
    val supabaseKey: String
)