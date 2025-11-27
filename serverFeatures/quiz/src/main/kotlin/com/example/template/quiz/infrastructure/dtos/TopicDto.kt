package com.example.template.quiz.infrastructure.dtos

import kotlinx.serialization.Serializable
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@Serializable
data class TopicDto @OptIn(ExperimentalUuidApi::class) constructor(
    val id: Uuid,
    val text: String
)
