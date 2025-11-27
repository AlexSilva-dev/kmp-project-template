package com.example.template.authentication.domain.useCases

import com.example.template.authentication.domain.entities.EmailSignInData
import com.example.template.authentication.domain.ports.AuthenticationRepository
import com.example.template.shared.app.domain.entities.Failure
import com.example.template.shared.app.domain.entities.Result
import com.example.template.shared.authentication.domain.entities.UserSession

class SignInWithEmailUseCase(
    private val authenticationRepository: AuthenticationRepository
) {
    suspend fun execute(
        emailSignInData: EmailSignInData
    ): Result<UserSession, Failure> {
        return authenticationRepository.signInWithEmail(
            signInData = emailSignInData
        )
    }
}
