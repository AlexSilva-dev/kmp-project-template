package com.example.template.quiz.infrastructure.dataSources.remote

import com.example.template.quiz.api.dtos.QuizDtoApi
import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.http.URLProtocol
import io.ktor.http.path
import com.example.template.quiz.api.dtos.TopicDtoApi
import com.example.template.quiz.api.dtos.mappers.toDomain
import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.infrastructure.dataSources.QuizDataSourceCommon
import com.example.template.settings.domain.entities.AppConfig
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


class QuizRemoteDataSourceImpl(
    private val client: HttpClient,
    private val appConfig: AppConfig
) : QuizDataSourceCommon {

    override suspend fun generateQuizzes(topicDtoApi: TopicDtoApi): List<Quiz> {
        val quizzesDtoApi: List<QuizDtoApi> = this.client.post {
            url {
                protocol = if (this@QuizRemoteDataSourceImpl.appConfig.serverProtocol == "http") {
                    URLProtocol.HTTP
                } else {
                    URLProtocol.HTTPS
                }
                host = this@QuizRemoteDataSourceImpl.appConfig.serverHost
                port = this@QuizRemoteDataSourceImpl.appConfig.serverPort
                path("/quiz/ai-create/topic")
            }
            contentType(type = ContentType.Application.Json)
            setBody(
                topicDtoApi
            )
        }.body()

        return quizzesDtoApi.map { it.toDomain() }
    }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun get(id: Uuid): Quiz? {
        val quiz: QuizDtoApi = this.client.post {
            url {
                protocol = if (this@QuizRemoteDataSourceImpl.appConfig.serverProtocol == "http") {
                    URLProtocol.HTTP
                } else {
                    URLProtocol.HTTPS
                }
                host = this@QuizRemoteDataSourceImpl.appConfig.serverHost
                port = this@QuizRemoteDataSourceImpl.appConfig.serverPort
                path("/quiz/${id.toString()}")
            }
            contentType(type = ContentType.Application.Json)
        }.body()

        return quiz.toDomain()
    }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun getByTopic(idTopic: Uuid): List<Quiz> {
        val quiz: List<QuizDtoApi> = this.client.get {
            url {
                protocol = if (this@QuizRemoteDataSourceImpl.appConfig.serverProtocol == "http") {
                    URLProtocol.HTTP
                } else {
                    URLProtocol.HTTPS
                }
                host = this@QuizRemoteDataSourceImpl.appConfig.serverHost
                port = this@QuizRemoteDataSourceImpl.appConfig.serverPort
                path("/quiz/topic/${idTopic.toString()}")
            }
            contentType(type = ContentType.Application.Json)
        }.body()

        return quiz.map { it.toDomain() }
    }
}