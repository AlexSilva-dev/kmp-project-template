package com.example.template.app.initializations

import com.example.template.app.di.composeAppTargetModule
import com.example.template.authentication.di.authenticationModule
import com.example.template.authentication.di.authenticationTargetModule
import com.example.template.data.di.dataModule
import com.example.template.data.di.dataTargetModule
import com.example.template.features.navigation.di.navigationModule
import com.example.template.network.di.networkModule
import com.example.template.quiz.di.quizModule
import com.example.template.ui.di.uiModule
import com.example.template.settings.di.settingsModule
import org.koin.core.KoinApplication
import org.koin.core.context.startKoin

/**
 * Inicia pelo TargetInitializations
 */
object KoinInit {
    fun execute(
        config: (KoinApplication.() -> Unit)? = null
        ) {
            startKoin {
                config?.invoke(this)
                modules(
                    authenticationModule,
                    authenticationTargetModule,
                    navigationModule,
                    uiModule,
                    settingsModule,
                    dataModule,
                    dataTargetModule,
                    networkModule,
                    composeAppTargetModule,
                    quizModule,
                    settingsModule,
                )
            }
        }
}