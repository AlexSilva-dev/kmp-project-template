package com.example.template.ai.infrastructure.services

import com.example.template.ai.infrastructure.services.strategies.AIStrategy

/*
* AIProviderFactory: Implementação da nossa porta de serviço de IA.
* Atua como um orquestrador que utiliza o padrão Strategy.
*
* Padrão de Projeto: Strategy (Context)
* - O que é: O padrão Strategy permite definir uma família de algoritmos,
* colocar cada um deles em uma classe separada e tornar seus objetos intercambiáveis.
* - Por que foi escolhido: Para permitir que diferentes "modos" de interagir com IA
* (usando Gemini, OpenAI, para gerar quizzes, para gerar poemas, etc.) possam ser
* adicionados ou alterados sem impactar o código que os utiliza (o Repository).
* - Benefícios: Flexibilidade, extensibilidade e aderência ao Princípio Aberto/Fechado (SOLID).
* Podemos adicionar novas estratégias sem modificar a fábrica.
*/
class AIProviderFactory(
    private val strategies: Set<AIStrategy> // Injetamos todas as estratégias disponíveis
) : AiServicePort {

    override suspend fun <T : Any> execute(request: AIRequest<T>): Result<T> {
        // Encontra a primeira estratégia que sabe lidar com a requisição
        val strategy = this.strategies.find { it.canHandle(request) }
            ?: return Result.failure(
                NotImplementedError(
                    message = "No AI strategy found that can handle request for ${request.outputSchema.simpleName}"
                )
            )

        // Delega a execução para a estratégia escolhida
        return strategy.execute(request)
    }
}