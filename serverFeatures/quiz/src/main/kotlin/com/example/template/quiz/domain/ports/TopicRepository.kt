package com.example.template.quiz.domain.ports

import com.example.template.quiz.domain.entities.Topic

interface TopicRepository {
    fun save(topic: Topic): Topic
    suspend fun all(): List<Topic>
}