package com.example.template.quiz.infrastructure.dtos

import ai.koog.agents.core.tools.annotations.LLMDescription
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("AiQuizzesDto")
@LLMDescription("Lista de perguntas e respostas para estudo")
data class AIQuizzesDto(
    @property:LLMDescription("Gere uma lista de 10 quiz")
    val quizzes: List<AIQuizDto>
)




