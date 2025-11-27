package com.example.template.quiz.infrastructure.dataSources.local.mappers

import com.example.template.quiz.domain.entities.Alternative
import com.example.template.quiz.infrastructure.dataSources.local.AlternativeDao
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.toKotlinUuid

@OptIn(ExperimentalUuidApi::class)
fun AlternativeDao.toDomain(): Alternative {
    return Alternative(
        id = this.id.value.toKotlinUuid(),
        answer = this.answer,
        isCorrect = this.isCorrect
    )
}