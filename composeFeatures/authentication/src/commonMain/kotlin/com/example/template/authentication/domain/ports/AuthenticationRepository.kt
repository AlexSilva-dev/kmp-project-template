package com.example.template.authentication.domain.ports

import com.example.template.authentication.domain.entities.EmailSignInData
import com.example.template.shared.app.domain.entities.Failure
import com.example.template.shared.app.domain.entities.Result
import com.example.template.shared.authentication.domain.entities.UserSession

interface AuthenticationRepository {
    suspend fun signUpWithEmail(signupDataEmail: EmailSignInData): Result<UserSession, Failure>
    suspend fun signInWithEmail(signInData: EmailSignInData): Result<UserSession, Failure>
    suspend fun logout(): Result<Unit, Failure>
}