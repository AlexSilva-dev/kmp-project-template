package com.example.template.quiz.infrastructure.dtos

import ai.koog.agents.core.tools.annotations.LLMDescription
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
@SerialName("AiQuizDto")
@LLMDescription("Pergunta e resposta (quiz)")
data class AIQuizDto(
    val question: String,
    val alternatives: List<AIAlternativesDto>
)
