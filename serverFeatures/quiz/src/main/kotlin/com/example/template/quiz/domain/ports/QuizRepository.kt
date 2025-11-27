package com.example.template.quiz.domain.ports

import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.domain.entities.Topic
import java.util.UUID
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface QuizRepository {
    suspend fun aiCreateQuizzes(topic: String): List<Quiz>
    suspend fun save(quiz: Quiz, topic: Topic): Quiz
    @OptIn(ExperimentalUuidApi::class)
    suspend fun get(id: Uuid): Quiz?
    @OptIn(ExperimentalUuidApi::class)
    suspend fun getByTopic(id: Uuid): List<Quiz>
}