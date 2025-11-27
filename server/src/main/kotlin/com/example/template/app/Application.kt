package com.example.template.app

import com.example.template.app.plugins.authenticationPlugin
import com.example.template.app.plugins.configureDatabasePlugin
import com.example.template.app.plugins.configureMonitoring
import com.example.template.app.plugins.configureRoutingPlugin
import com.example.template.app.plugins.contentNegotiationPlugin
import com.example.template.app.plugins.corsPlugin
import com.example.template.app.plugins.koinPlugin
import com.example.template.settings.di.serverSettingsModule
import com.example.template.settings.domain.entities.DatabaseConfig
import com.example.template.settings.domain.entities.JwtConfig // New import
import com.example.template.settings.domain.entities.ServerSettings
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import org.koin.core.context.startKoin
import org.koin.java.KoinJavaComponent.getKoin
import org.koin.ktor.ext.inject

fun main() {
    startKoin {
        modules(
            serverSettingsModule // Corrected: only serverSettingsModule here
        )
    }

    val serverSettings: ServerSettings = getKoin().get()

    embeddedServer(
        factory = Netty,
        port = serverSettings.serverPort,
        host = "0.0.0.0",
        module = Application::module,
        watchPaths = listOf("classes", "resources")
    )
        .start(wait = true)
}

/**
 * A ordem da inicialização importa
 */
fun Application.module() {
    val databaseConfig by inject<DatabaseConfig>()
    val jwtConfig by inject<JwtConfig>() // Inject JwtConfig
    val serverSettings by inject<ServerSettings>()

    configureMonitoring()
    corsPlugin(serverSettings)
    koinPlugin()
    authenticationPlugin(jwtConfig) // Pass JwtConfig
    contentNegotiationPlugin()
    configureRoutingPlugin()
    configureDatabasePlugin(databaseConfig)
}