package com.example.template.quiz.infrastructure.dataSources.local.mappers

import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.domain.entities.Topic
import com.example.template.quiz.infrastructure.dataSources.local.TopicDao
import kotlin.time.ExperimentalTime
import kotlin.time.toKotlinInstant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.toKotlinUuid

@OptIn(ExperimentalUuidApi::class, ExperimentalTime::class, ExperimentalTime::class)
fun TopicDao.toDomain(): Topic {
    return Topic(
        id = this.id.value.toKotlinUuid(),
        text = this.text,
        quizzes = this.quizzes.map { it.toDomain() },
        createdAt = this.createAt.toInstant().toKotlinInstant(),
        updatedAt = this.updateAt.toInstant().toKotlinInstant(),
    )
}