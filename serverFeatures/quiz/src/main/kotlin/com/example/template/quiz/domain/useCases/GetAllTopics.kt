package com.example.template.quiz.domain.useCases

import com.example.template.quiz.domain.entities.Topic
import com.example.template.quiz.domain.ports.TopicRepository
import kotlinx.coroutines.runBlocking

class GetAllTopics(
    private val topicRepository: TopicRepository
) {
    fun execute(): List<Topic> {
        return  runBlocking {
            topicRepository.all()
        }
    }
}