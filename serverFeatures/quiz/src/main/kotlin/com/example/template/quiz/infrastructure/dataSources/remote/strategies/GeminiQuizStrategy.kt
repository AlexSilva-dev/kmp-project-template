package com.example.template.quiz.infrastructure.dataSources.remote.strategies

import ai.koog.agents.core.agent.AIAgent
import ai.koog.agents.core.agent.config.AIAgentConfig
import ai.koog.agents.core.agent.entity.AIAgentGraphStrategy
import ai.koog.agents.core.dsl.builder.forwardTo
import ai.koog.agents.core.dsl.builder.strategy
import ai.koog.agents.core.dsl.extension.nodeLLMRequest
import ai.koog.agents.core.tools.ToolRegistry
import ai.koog.prompt.dsl.prompt
import ai.koog.prompt.executor.clients.google.GoogleModels
import ai.koog.prompt.executor.llms.all.simpleGoogleAIExecutor
import ai.koog.prompt.message.Message
import ai.koog.prompt.structure.StructureFixingParser
import com.example.template.ai.infrastructure.services.AIRequest
import com.example.template.ai.infrastructure.services.strategies.AIStrategy
import com.example.template.quiz.infrastructure.dtos.AIAlternativesDto
import com.example.template.quiz.infrastructure.dtos.AIQuizDto
import com.example.template.quiz.infrastructure.dtos.AIQuizzesDto
import kotlinx.serialization.json.Json

import com.example.template.settings.domain.entities.AiConfig // New import

class GeminiQuizStrategy(
    private val aiConfig: AiConfig
) : AIStrategy {

    private val targetModel = GoogleModels.Gemini2_5Flash

    private val safeJson = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    override fun canHandle(request: AIRequest<*>): Boolean {
        return request.outputSchema == AIQuizzesDto::class
    }

    override suspend fun <T : Any> execute(request: AIRequest<T>): Result<T> {
        return try {
            val promptText = request.prompt.build()
            val agentConfig = createAgentConfig(
                promptText = promptText,
            )

            val agent = AIAgent(
                agentConfig = agentConfig,
                promptExecutor = simpleGoogleAIExecutor(apiKey = aiConfig.apiKey), // Use aiConfig.apiKey
                strategy = createKoogStrategy(),
                toolRegistry = ToolRegistry.EMPTY
            )

            val responseAi: String = agent.run(request.input)

            if (responseAi.isBlank()) {
                return Result.failure(Exception("AI response was empty."))
            }

            @Suppress("UNCHECKED_CAST")
            val result = safeJson.decodeFromString(AIQuizzesDto.serializer(), responseAi) as T
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun createAgentConfig(promptText: String): AIAgentConfig {
        return AIAgentConfig(
            prompt = prompt(id = "create-quizzes-strategy-prompt") { promptText },
            model = targetModel,
            maxAgentIterations = 5
        )
    }

    private fun createKoogStrategy(): AIAgentGraphStrategy<String, String> {
        return strategy<String, String>("create-quizzes") {

            val setup by nodeLLMRequest()

            val getStructuredData by node<Message.Response, String> {
                val structuredResponse = llm.writeSession {
                    this.requestLLMStructured<AIQuizzesDto>(
                        examples = getExamples(),
                        fixingParser = StructureFixingParser(
                            fixingModel = this@GeminiQuizStrategy.targetModel,
                            retries = 3
                        )
                    )
                }

                val aiQuizzesDto: AIQuizzesDto = structuredResponse
                    .map { it.structure }
                    .getOrElse {
                        throw IllegalStateException("Falha ao estruturar JSON: ${it.message}", it)
                    }

                safeJson.encodeToString(AIQuizzesDto.serializer(), aiQuizzesDto)
            }

            edge(nodeStart forwardTo setup)
            edge(setup forwardTo getStructuredData)
            edge(getStructuredData forwardTo nodeFinish)
        }
    }

    private fun getExamples(): List<AIQuizzesDto> {
        return listOf(
            AIQuizzesDto(
                quizzes = listOf(
                    AIQuizDto(
                        question = "O que são números pares?",
                        alternatives = listOf(
                            AIAlternativesDto(answer = "Divisiveis por 2", isCorrect = true),
                            AIAlternativesDto(answer = "Divisiveis por 4", isCorrect = false),
                            AIAlternativesDto(answer = "Divisiveis por 3", isCorrect = false),
                            AIAlternativesDto(answer = "Divisiveis somente por ele mesmo", isCorrect = false)
                        )
                    )
                )
            )
        )
    }
}