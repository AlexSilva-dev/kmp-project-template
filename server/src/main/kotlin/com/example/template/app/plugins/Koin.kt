package com.example.template.app.plugins

import com.example.template.ai.di.aiModule
import com.example.template.app.di.serverModule
import com.example.template.utils.di.utilsModule
import com.example.template.settings.di.serverSettingsModule
import io.ktor.server.application.Application
import io.ktor.server.application.install
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger
import quizModule

fun Application.koinPlugin() {
    install(Koin) {
        slf4jLogger()
        modules(
            quizModule,
            aiModule,
            utilsModule,
            serverModule,
            serverSettingsModule,
        )
    }
}
