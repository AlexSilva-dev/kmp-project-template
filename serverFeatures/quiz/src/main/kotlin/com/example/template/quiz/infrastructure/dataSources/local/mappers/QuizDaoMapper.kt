package com.example.template.quiz.infrastructure.dataSources.local.mappers

import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.infrastructure.dataSources.local.QuizDao
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.toKotlinUuid

@OptIn(ExperimentalUuidApi::class)
fun QuizDao.toDomain(): Quiz {
    return Quiz(
        id = this.id.value.toKotlinUuid(),
        question = this.question,
        alternatives = this.alternative.map {
            it.toDomain()
        }
    )
}