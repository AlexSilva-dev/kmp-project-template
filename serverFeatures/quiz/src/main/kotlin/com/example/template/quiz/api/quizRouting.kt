package com.example.template.quiz.api

import com.example.template.quiz.api.controllers.QuizController
import com.example.template.quiz.api.controllers.TopicController
import io.ktor.server.application.Application
import io.ktor.server.auth.authenticate
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.route
import io.ktor.server.routing.routing
import org.koin.ktor.ext.inject
import kotlin.getValue

fun Application.quizRouting() {

    routing {
        val quizController by inject<QuizController>()
        val topicController by inject<TopicController>()

        authenticate(
            "auth-jwt"
        ) {
            route("/quiz") {
                post("/ai-create/topic") {
                    quizController.createQuizByTopic(call)
                }

                get("/{id}") {
                    quizController.get(call)
                }

                get("/topic/{idTopic}") {
                    quizController.getByTopic(call)
                }
            }

            route("/topic") {
                post() {
                    topicController.save(call)
                }

                get() {
                    topicController.getAll(call)
                }
            }
        }
    }
}