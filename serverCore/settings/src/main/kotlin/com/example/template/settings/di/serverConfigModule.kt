package com.example.template.settings.di

import com.example.template.settings.domain.entities.AiConfig
import com.example.template.settings.domain.entities.DatabaseConfig
import com.example.template.settings.domain.entities.JwtConfig
import com.example.template.settings.domain.entities.ServerSettings
import io.github.cdimascio.dotenv.dotenv
import org.koin.dsl.module

val dotenv = dotenv()

val serverSettingsModule = module {
    single {
        ServerSettings(
            isDevelopment = System.getProperty("is_development").toBoolean(),
            serverPort =dotenv["SERVER_PORT"]?.toInt() ?: 8080
        )
    }

    single {
        DatabaseConfig(
            driver = dotenv["DATABASE_DRIVER"],
            url = dotenv["DATABASE_URL"],
            user = dotenv["DATABASE_USER"],
            password =dotenv["DATABASE_PASSWORD"]
        )
    }

    single {
        AiConfig(
            apiKey = dotenv["GEMINI_API_KEY"]
        )
    }

    single {
        JwtConfig(
            secret =dotenv["JWT_SECRET"]
        )
    }
}