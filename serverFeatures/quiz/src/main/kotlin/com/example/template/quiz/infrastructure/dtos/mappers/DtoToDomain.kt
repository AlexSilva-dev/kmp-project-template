package com.example.template.quiz.infrastructure.dtos.mappers

import com.example.template.quiz.domain.entities.Alternative
import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.infrastructure.dtos.AlternativesDto
import com.example.template.quiz.infrastructure.dtos.QuizDto
import com.example.template.quiz.infrastructure.dtos.QuizzesDto
import kotlin.uuid.ExperimentalUuidApi


// --- Funções de Extensão para Converter DTOs para Entidades de Domínio ---

/**
 * Converte um AlternativesDto (infraestrutura) para Alternatives (domínio).
 */
@OptIn(ExperimentalUuidApi::class, ExperimentalUuidApi::class)
fun AlternativesDto.toDomain(): Alternative {
    return Alternative(
        id = this.id, // Mapeia o ID
        answer = this.answer,
        isCorrect = this.isCorrect
    )
}

/**
 * Converte um QuizDto (infraestrutura) para Quiz (domínio).
 */
@OptIn(ExperimentalUuidApi::class)
fun QuizDto.toDomain(): Quiz {
    return Quiz(
        id = this.id, // Mapeia o ID
        question = this.question,
        alternatives = this.alternatives.map { it.toDomain() }
    )
}
