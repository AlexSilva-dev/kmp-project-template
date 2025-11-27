package com.example.template.quiz.domain.useCases

import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.domain.ports.QuizRepository
import com.example.template.quiz.domain.useCases.interfaces.GetQuizzesByTopicUseCase
import kotlinx.coroutines.runBlocking
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

class GetQuizzesByTopicUseCaseImpl(
    private val quizRepository: QuizRepository,
): GetQuizzesByTopicUseCase {

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun execute(idTopic: Uuid): List<Quiz> {
        val quizzes: List<Quiz> = runBlocking {
            this@GetQuizzesByTopicUseCaseImpl
                .quizRepository.getByTopic(id = idTopic)
        }

        return quizzes
    }
}