package com.example.template.ai.infrastructure.services.strategies

import com.example.template.ai.infrastructure.services.AIRequest

/*
* AIStrategy: Define o contrato para uma estratégia de execução de IA.
* É a essência do padrão Strategy, permitindo que algoritmos (modos de chamar a IA)
* sejam intercambiáveis.
*/
interface AIStrategy {
    /*
    * Verifica se esta estratégia é capaz de lidar com a requisição dada.
    * Isso permite que o nosso Factory selecione a estratégia correta dinamicamente.
    */
    fun canHandle(request: AIRequest<*>): Boolean

    /*
    * Executa a lógica específica da estratégia para a requisição.
    */
    suspend fun <T : Any> execute(request: AIRequest<T>): Result<T>
}
