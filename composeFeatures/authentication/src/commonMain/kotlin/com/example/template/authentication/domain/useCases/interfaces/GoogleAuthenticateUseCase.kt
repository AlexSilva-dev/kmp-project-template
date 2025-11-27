package com.example.template.authentication.domain.useCases.interfaces

import com.example.template.app.ui.ui.viewModels.BaseState

interface GoogleAuthenticateUseCase {
    suspend fun execute(): BaseState<Unit>
}