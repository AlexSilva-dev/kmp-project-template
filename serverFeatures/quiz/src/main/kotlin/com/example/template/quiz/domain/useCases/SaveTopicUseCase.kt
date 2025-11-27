package com.example.template.quiz.domain.useCases

import com.example.template.quiz.domain.entities.Topic
import com.example.template.quiz.domain.ports.TopicRepository

class SaveTopicUseCase(
    val repository: TopicRepository
) {
    fun execute(topic: Topic): Topic {
        return this.repository.save(topic = topic)
    }
}