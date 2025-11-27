package com.example.template.quiz.infrastructure.dtos

import kotlinx.serialization.Serializable

@Serializable
data class QuizzesDto(
    val quizzes: List<QuizDto>
)

