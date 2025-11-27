package com.example.template.utils.di

import com.example.template.utils.ResourceIO
import org.koin.core.module.Module
import org.koin.dsl.module

val utilsModule: Module = module {
    // ResourceIO is a Kotlin `object`, so we can provide it directly as a singleton.
    single { ResourceIO }
}
