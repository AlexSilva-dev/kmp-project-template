package com.example.template.quiz.domain.useCases

import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.domain.entities.Topic
import com.example.template.quiz.domain.ports.QuizRepository
import kotlinx.coroutines.runBlocking
import kotlin.time.ExperimentalTime
import kotlin.uuid.ExperimentalUuidApi

class CreateQuizzesByTopicUseCase(
    private val repository: QuizRepository
) {
    @OptIn(ExperimentalUuidApi::class, ExperimentalTime::class)
    fun execute(
        topic: Topic
    ): List<Quiz> {
        if (topic.id == null || topic.text == null) {
            throw IllegalArgumentException("Invalid topic")
        }
        var quizzes: List<Quiz>
        runBlocking {
            val quizzesGenerated: List<Quiz> = this@CreateQuizzesByTopicUseCase
                .repository.aiCreateQuizzes(topic = topic.text!!)

            quizzes = quizzesGenerated.map { quiz ->
                this@CreateQuizzesByTopicUseCase
                    .repository.save(
                        quiz = quiz,
                        topic = topic
                    )
            }
        }
        return quizzes
    }
}