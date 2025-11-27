package com.example.template.authentication.domain.useCases

import com.example.template.shared.app.domain.entities.Failure
import com.example.template.shared.app.domain.entities.Result
import com.example.template.authentication.domain.entities.EmailSignInData
import com.example.template.authentication.domain.ports.AuthenticationRepository
import com.example.template.shared.authentication.domain.entities.UserSession
import com.example.template.user.domain.entities.User

class SignUpWithEmailUseCase(
    private val authenticationRepository: AuthenticationRepository
) {

    suspend fun execute(
        emailSignInData: EmailSignInData
    ): Result<UserSession, Failure> {
        return this.authenticationRepository.signUpWithEmail(
            signupDataEmail = emailSignInData
        )
    }
}
