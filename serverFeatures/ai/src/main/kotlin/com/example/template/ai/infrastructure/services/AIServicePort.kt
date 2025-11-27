package com.example.template.ai.infrastructure.services

import kotlin.reflect.KClass

/**
* AIPrompt: Representa um template de prompt que pode ser preenchido com parâmetros.
* Isso nos permite separar a lógica do prompt do serviço que o executa.
*/
data class AIPrompt(
    val template: String,
    val params: Map<String, String> = emptyMap()
) {
    fun build(): String {
        var builtPrompt = template
        params.forEach { (key, value) ->
            builtPrompt = builtPrompt.replace("{{$key}}", value)
        }
        return builtPrompt
    }
}

/**
* AIRequest: Encapsula tudo que é necessário para uma requisição de IA,
* incluindo o prompt, o tipo de resposta esperado (KClass) e metadados opcionais.
*
 * @property AIPrompt Instruction to AI
 * @property input Input user
*/
data class AIRequest<T : Any>(
    val prompt: AIPrompt,
    val input: String,
    val outputSchema: KClass<T>,
    val metadata: Map<String, Any> = emptyMap() // Ex: model, temperature, etc.
)

/**
* AiServicePort: A nova interface genérica. Ela recebe uma requisição estruturada
* e retorna um objeto tipado, aplicando o padrão de Inversão de Dependência.
*/
interface AiServicePort {
    suspend fun <T : Any> execute(request: AIRequest<T>): Result<T>
}