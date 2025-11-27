package com.example.template.quiz.api.controllers

import com.example.template.quiz.api.dtos.QuizDtoApi
import com.example.template.quiz.api.dtos.TopicDtoApi
import com.example.template.quiz.api.dtos.mappers.toDomain
import com.example.template.quiz.api.dtos.mappers.toDtoApi
import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.domain.entities.Topic
import com.example.template.quiz.domain.useCases.CreateQuizzesByTopicUseCase
import com.example.template.quiz.domain.useCases.interfaces.GetQuizUseCase
import com.example.template.quiz.domain.useCases.GetQuizzesByTopicUseCaseImpl
import io.ktor.http.HttpStatusCode
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.response.respondNullable
import io.ktor.server.routing.RoutingCall
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class QuizController(
    private val createQuizzesByTopicUseCase: CreateQuizzesByTopicUseCase,
    private val getQuizUseCase: GetQuizUseCase,
    private val getQuizzesByTopicUseCase: GetQuizzesByTopicUseCaseImpl,
) {
    @OptIn(ExperimentalUuidApi::class)
    suspend fun createQuizByTopic(call: RoutingCall) {
        val topicDtoApi: TopicDtoApi = call.receive<TopicDtoApi>()
        val topic: Topic = topicDtoApi.toDomain()
        if (topic.id == null || topic.text == null) {
            call.respondNullable(
                status = HttpStatusCode.BadRequest,
                message = "Invalid topic"
            )
        }
        val result: List<Quiz> = this.createQuizzesByTopicUseCase.execute(
            topic = topic
        )
        call.respond(result.map { it.toDtoApi() })
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun get(call: RoutingCall) {
        try {
            val id: Uuid = Uuid.parse(call.parameters["id"]!!)
            val quiz: Quiz? = this.getQuizUseCase.execute(id)
            if (quiz == null) {
                call.respondNullable(
                    status = HttpStatusCode.NotFound,
                    message = "Quiz not found"
                )
                return
            }
            call.respond(quiz.toDtoApi())
        } catch(_: Exception) {
            call.respondNullable(
                status = HttpStatusCode.BadRequest,
                message = "Invalid id"
            )
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    suspend fun getByTopic(call: RoutingCall) {
        try {
            val idTopic: Uuid = Uuid.parse(call.parameters["idTopic"]!!)
            val quizzes: List<Quiz> = this.getQuizzesByTopicUseCase.execute(
                idTopic = idTopic
            )
            if (quizzes.isEmpty()) {
                call.respondNullable(
                    status = HttpStatusCode.NotFound,
                    message = "Quizzes not found"
                )
            }
            call.respond<List<QuizDtoApi>>(
                quizzes.map { it.toDtoApi() }
            )
        } catch (e: Exception) {
            call.respondNullable(
                status = HttpStatusCode.BadRequest,
                message = "Invalid id"
            )
        }
    }
}