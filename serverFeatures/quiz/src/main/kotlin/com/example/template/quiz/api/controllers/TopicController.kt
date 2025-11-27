package com.example.template.quiz.api.controllers

import com.example.template.quiz.api.dtos.TopicDtoApi
import com.example.template.quiz.api.dtos.mappers.toDomain
import com.example.template.quiz.api.dtos.mappers.toDtoApi
import com.example.template.quiz.domain.entities.Topic
import com.example.template.quiz.domain.useCases.GetAllTopics
import com.example.template.quiz.domain.useCases.SaveTopicUseCase
import io.ktor.server.request.receive
import io.ktor.server.response.respond
import io.ktor.server.routing.RoutingCall
import kotlinx.coroutines.runBlocking

class TopicController(
    private val saveTopicUseCase: SaveTopicUseCase,
    private val getAllTopics: GetAllTopics,
) {

    suspend fun save(call: RoutingCall) {
        val topic: TopicDtoApi = call.receive<TopicDtoApi>()
        val topicResult: Topic = this.saveTopicUseCase.execute(topic = topic.toDomain())
        val topicDtoApi: TopicDtoApi = topicResult.toDtoApi()
        call.respond(topicDtoApi)
    }

    suspend fun getAll(call: RoutingCall) {
        val topics: List<Topic> = runBlocking {
            this@TopicController.getAllTopics.execute()
        }
        call.respond<List<TopicDtoApi>>(
            topics.map {
                it.toDtoApi()
            }
        )
    }
}