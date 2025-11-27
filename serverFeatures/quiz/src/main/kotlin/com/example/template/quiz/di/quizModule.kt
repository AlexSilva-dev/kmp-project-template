import com.example.template.ai.infrastructure.services.strategies.AIStrategy
import com.example.template.quiz.api.controllers.QuizController
import com.example.template.quiz.api.controllers.TopicController
import com.example.template.quiz.domain.ports.QuizRepository
import com.example.template.quiz.domain.ports.TopicRepository
import com.example.template.quiz.domain.useCases.CreateQuizzesByTopicUseCase
import com.example.template.quiz.domain.useCases.GetAllTopics
import com.example.template.quiz.domain.useCases.GetQuizUseCaseImpl
import com.example.template.quiz.domain.useCases.GetQuizzesByTopicUseCaseImpl
import com.example.template.quiz.domain.useCases.SaveTopicUseCase
import com.example.template.quiz.domain.useCases.interfaces.GetQuizUseCase
import com.example.template.quiz.infrastructure.dataSources.remote.strategies.GeminiQuizStrategy
import com.example.template.quiz.infrastructure.repositories.QuizRepositoryImpl
import com.example.template.quiz.infrastructure.repositories.TopicRepositoryImpl
import org.koin.core.module.Module
import org.koin.core.qualifier.named
import org.koin.dsl.module

val quizModule: Module = module {

    // Controllers
    single {
        QuizController(
            createQuizzesByTopicUseCase = get(),
            getQuizUseCase = get(),
            getQuizzesByTopicUseCase = get()
        )
    }
    single {
        TopicController(
            saveTopicUseCase = get(),
            getAllTopics = get()
        )
    }

    // UseCases
    single {
        CreateQuizzesByTopicUseCase(repository = get())
    }

    single {
        GetAllTopics(
            topicRepository = get()
        )
    }

    single {
        SaveTopicUseCase(repository = get())
    }

    single<GetQuizUseCase> {
        GetQuizUseCaseImpl(quizRepository = get())
    }

    single {
        GetQuizzesByTopicUseCaseImpl(quizRepository = get())
    }

    // Repositories
    single<TopicRepository> { TopicRepositoryImpl() }
    single<QuizRepository> { QuizRepositoryImpl(aiService = get(), resourceIO = get()) }

    // AI Strategies provided by this feature
    // This bean will be collected by the AiServicePort provider in the 'ai' module
    single<AIStrategy>(named("GeminiQuizStrategy")) {
        GeminiQuizStrategy(aiConfig = get()) // Inject AiConfig
    }
}
