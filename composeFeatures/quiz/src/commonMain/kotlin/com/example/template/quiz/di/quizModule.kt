package com.example.template.quiz.di

import com.example.template.network.di.HttpClients
import com.example.template.quiz.domain.ports.QuizRepository
import com.example.template.quiz.domain.ports.TopicRepository
import com.example.template.quiz.domain.useCases.AiGenerateQuizzesUseCase
import com.example.template.quiz.domain.useCases.GetAllTopicsUseCase
import com.example.template.quiz.domain.useCases.GetQuizzesByTopicUseCaseImpl
import com.example.template.quiz.domain.useCases.interfaces.GetAllTopicsUseCaseCommon
import com.example.template.quiz.domain.useCases.interfaces.GetQuizzesByTopicUseCaseCommon
import com.example.template.quiz.infrastructure.dataSources.QuizDataSourceCommon
import com.example.template.quiz.infrastructure.dataSources.TopicDataSourceCommon
import com.example.template.quiz.infrastructure.dataSources.remote.QuizRemoteDataSourceImpl
import com.example.template.quiz.infrastructure.dataSources.remote.TopicRemoteDataSourceImpl
import com.example.template.quiz.infrastructure.repositories.QuizRepositoryCommonImpl
import com.example.template.quiz.infrastructure.repositories.TopicRepositoryCommonImpl
import com.example.template.quiz.ui.viewModels.FlashcardHomeViewModel
import com.example.template.quiz.ui.viewModels.FlashcardViewModel
import com.example.template.quiz.ui.viewModels.TopicsViewModel
import org.koin.core.module.Module
import org.koin.dsl.module

val quizModule: Module = module {

    // ViewModels
    factory { TopicsViewModel(get(), get()) }
    factory { FlashcardViewModel(get()) }
    factory { FlashcardHomeViewModel(get()) }

    // UseCases
    factory<GetAllTopicsUseCaseCommon> { GetAllTopicsUseCase(get()) }
    factory { AiGenerateQuizzesUseCase(get(), get()) }
    factory<GetQuizzesByTopicUseCaseCommon> { GetQuizzesByTopicUseCaseImpl(get()) }

    // Repositories
    single<TopicRepository> { TopicRepositoryCommonImpl(get()) }
    single<QuizRepository> { QuizRepositoryCommonImpl(get()) }

    // DataSources
    single<TopicDataSourceCommon> {
        TopicRemoteDataSourceImpl(
            get(HttpClients.Authenticated),
            appConfig = get()
        )
    }
    single<QuizDataSourceCommon> {
        QuizRemoteDataSourceImpl(
            get(HttpClients.Authenticated),
            appConfig = get()
        )
    }
}
