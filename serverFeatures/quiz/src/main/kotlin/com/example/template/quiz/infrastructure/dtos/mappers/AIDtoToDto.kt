package com.example.template.quiz.infrastructure.dtos.mappers

import com.example.template.quiz.infrastructure.dtos.AIAlternativesDto
import com.example.template.quiz.infrastructure.dtos.AIQuizDto
import com.example.template.quiz.infrastructure.dtos.AIQuizzesDto
import com.example.template.quiz.infrastructure.dtos.AlternativesDto
import com.example.template.quiz.infrastructure.dtos.QuizDto
import com.example.template.quiz.infrastructure.dtos.QuizzesDto
import kotlin.uuid.ExperimentalUuidApi

// --- Funções de Extensão para Conversão ---

/**
 * Converte um AIAlternativesDto para AlternativesDto.
 * Os IDs não são transferidos, pois AIAlternativesDto não os possui.
 */
@OptIn( ExperimentalUuidApi::class)
fun AIAlternativesDto.toAlternativesDto(): AlternativesDto {
    return AlternativesDto(
        id = null,
        answer = this.answer,
        isCorrect = this.isCorrect
    )
}

/**
 * Converte um AIQuizDto para QuizDto.
 * Os IDs não são transferidos, pois AIQuizDto não os possui.
 */
@OptIn(ExperimentalUuidApi::class)
fun AIQuizDto.toQuizDto(): QuizDto {
    return QuizDto(
        id = null,
        question = this.question,
        alternatives = this.alternatives.map { it.toAlternativesDto() }
    )
}

/**
 * Converte um AIQuizzesDto para QuizzesDto.
 */
fun AIQuizzesDto.toQuizzesDto(): QuizzesDto {
    return QuizzesDto(
        quizzes = this.quizzes.map { it.toQuizDto() }
    )
}