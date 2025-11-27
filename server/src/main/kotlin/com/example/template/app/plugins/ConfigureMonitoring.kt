package com.example.template.app.plugins

import io.ktor.server.application.*
import io.ktor.server.plugins.calllogging.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.http.*
import io.ktor.server.plugins.statuspages.StatusPages
import org.slf4j.event.Level

fun Application.configureMonitoring() {

    // 1. CallLogging: Loga todas as requisições HTTP (Sucesso e Erro de Status)
    install(CallLogging) {
        level = Level.INFO // Define o nível mínimo para aparecer
        format { call ->
            val status = call.response.status()
            val httpMethod = call.request.httpMethod.value
            val userAgent = call.request.userAgent()
            "Status: $status | Method: $httpMethod | Path: ${call.request.uri} | Agent: $userAgent"
        }
        // Opcional: Filtrar para logar apenas o que importa (ex: tirar health checks)
        filter { call -> call.request.path().startsWith("/") }
    }

    // 2. StatusPages: Captura Exceções e printa o StackTrace no console
    install(StatusPages) {
        exception<Throwable> { call, cause ->
            // AQUI está o segredo para ver o erro no console:
            call.application.environment.log.error("ERRO CRÍTICO na rota ${call.request.uri}", cause)

            // Responde ao cliente
            call.respondText(text = "500: $cause", status = HttpStatusCode.InternalServerError)
        }
    }
}