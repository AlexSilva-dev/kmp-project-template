package com.example.template.quiz.domain.useCases

import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.domain.ports.QuizRepository
import com.example.template.quiz.domain.useCases.interfaces.GetQuizUseCase
import kotlinx.coroutines.runBlocking
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class GetQuizUseCaseImpl(
    private val quizRepository: QuizRepository
): GetQuizUseCase {

    @OptIn(ExperimentalUuidApi::class)
    override fun execute(id: Uuid): Quiz? {
        val quiz: Quiz? = runBlocking {
            this@GetQuizUseCaseImpl.quizRepository.get(id)
        }

        return quiz
    }
}