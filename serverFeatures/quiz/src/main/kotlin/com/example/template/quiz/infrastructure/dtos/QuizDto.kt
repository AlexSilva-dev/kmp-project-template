package com.example.template.quiz.infrastructure.dtos

import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid


@Serializable
data class QuizDto @OptIn(ExperimentalUuidApi::class) constructor(
    val id: Uuid? = null,
    val question: String,
    val alternatives: List<AlternativesDto>
)

