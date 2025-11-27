package com.example.template.quiz.domain.useCases.interfaces

import com.example.template.quiz.domain.entities.Quiz
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

interface GetQuizzesByTopicUseCase {
    @OptIn(ExperimentalUuidApi::class)
    suspend fun execute(idTopic: Uuid): List<Quiz>
}