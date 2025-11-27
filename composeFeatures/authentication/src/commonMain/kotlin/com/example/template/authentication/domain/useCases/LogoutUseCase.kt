package com.example.template.authentication.domain.useCases

import com.example.template.authentication.domain.ports.AuthenticationRepository
import com.example.template.shared.app.domain.entities.Failure
import com.example.template.shared.app.domain.entities.Result

class LogoutUseCase(
    private val authenticationRepository: AuthenticationRepository
) {

    suspend fun execute() {
        this.authenticationRepository.logout()
    }
}