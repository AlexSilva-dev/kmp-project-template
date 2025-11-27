package com.example.template.app.plugins

import com.example.template.quiz.api.quizRouting
import io.ktor.server.application.Application


fun Application.configureRoutingPlugin() {
    quizRouting()
}