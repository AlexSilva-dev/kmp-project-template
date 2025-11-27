package com.example.template.quiz.infrastructure.dtos

import ai.koog.agents.core.tools.annotations.LLMDescription
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("AIAlternativesDto")
@LLMDescription("Respostas possíveis de um Quiz")
data class AIAlternativesDto(
    val answer: String,
    val isCorrect: Boolean
)
