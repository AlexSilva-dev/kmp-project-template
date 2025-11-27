package com.example.template.ai.di

import com.example.template.ai.infrastructure.services.AIProviderFactory
import com.example.template.ai.infrastructure.services.AiServicePort
import com.example.template.ai.infrastructure.services.strategies.AIStrategy
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

val aiModule: Module = module {

    // Provides the generic AI Service, collecting all available strategies
    single<AiServicePort> {
        AIProviderFactory(
            strategies = getAll<AIStrategy>().toSet()
        )
    }
}
