package com.example.template.quiz.infrastructure.repositories

import com.example.template.quiz.domain.ports.QuizRepository
import com.example.template.quiz.infrastructure.dtos.AIQuizzesDto
import com.example.template.ai.infrastructure.services.AIPrompt
import com.example.template.ai.infrastructure.services.AIRequest
import com.example.template.ai.infrastructure.services.AiServicePort
import com.example.template.quiz.domain.entities.Quiz
import com.example.template.quiz.domain.entities.Topic
import com.example.template.quiz.infrastructure.dataSources.local.AlternativeDao
import com.example.template.quiz.infrastructure.dataSources.local.QuizDao
import com.example.template.quiz.infrastructure.dataSources.local.TopicDao
import com.example.template.quiz.infrastructure.dataSources.local.mappers.toDomain
import com.example.template.quiz.infrastructure.dtos.QuizzesDto
import com.example.template.quiz.infrastructure.dtos.mappers.toDomain
import com.example.template.quiz.infrastructure.dtos.mappers.toQuizzesDto
import com.example.template.utils.ResourceIO
import org.jetbrains.exposed.v1.jdbc.transactions.transaction
import java.io.InputStream
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid
import kotlin.uuid.toJavaUuid

class QuizRepositoryImpl(
    private val aiService: AiServicePort,
    private val resourceIO: ResourceIO,
    private val pathPrompt: String = "prompts/GenerationQuizzes.md",
): QuizRepository {

    override suspend fun aiCreateQuizzes(topic: String): List<Quiz> {
        val prompt = AIPrompt(
            template = this.getQuizPromptTemplate(),
        )

        val request = AIRequest(
            prompt = prompt,
            input = topic,
            outputSchema = AIQuizzesDto::class
        )

        val result: Result<AIQuizzesDto> = aiService.execute(request)

        val aiQuizzesDto: AIQuizzesDto = result.fold(
            onSuccess = { it },
            onFailure = {
                // @todo adicionar de erro adequado
                AIQuizzesDto(
                    quizzes = emptyList()
                )
            }
        )
        val quizzesDto: QuizzesDto = aiQuizzesDto.toQuizzesDto()
        val quizzes: List<Quiz> = quizzesDto.quizzes.map { it.toDomain() }
        return quizzes
    }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun save(
        quiz: Quiz,
        topic: Topic
    ): Quiz {
        if (topic.id == null) {
            throw IllegalArgumentException("Topic id cannot be null")
        }
        if (quiz.question == null) {
            throw IllegalArgumentException("Quiz question cannot be null")
        }

        val savedQuiz: Quiz = transaction {
            val newQuizDao = QuizDao.new {
                this.question = quiz.question!!
                this.topic = TopicDao[topic.id!!.toJavaUuid()]
            }

            quiz.alternatives.forEach { alternative ->
                AlternativeDao.new {
                    this.answer = alternative.answer
                    this.isCorrect = alternative.isCorrect
                    this.quiz = newQuizDao
                }
            }
            newQuizDao.toDomain()
        }

        return savedQuiz
    }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun get(id: Uuid): Quiz? {
        return transaction {
            QuizDao[id.toJavaUuid()].toDomain()
        }
    }

    @OptIn(ExperimentalUuidApi::class)
    override suspend fun getByTopic(id: Uuid): List<Quiz> {
        return transaction {
            val topicDao = TopicDao.findById(id.toJavaUuid())
            val topic = topicDao?.toDomain()
            topicDao?.quizzes?.map { it.toDomain() } ?: emptyList()
        }
    }

    fun getQuizPromptTemplate(): String {
        val inputStream: InputStream = this.resourceIO.loadResourceContent(
            resourcePath = this.pathPrompt
        )
        return inputStream.readAllBytes().decodeToString()
    }
}