package com.example.template.authentication.infrastructure.dataSources

import com.example.template.authentication.domain.entities.EmailSignInData
import com.example.template.shared.app.domain.entities.Failure
import com.example.template.shared.app.domain.entities.Result
import com.example.template.shared.authentication.domain.entities.UserSession

interface AuthenticationDataSource {
    suspend fun logout()
    suspend fun signUpWithEmail(emailSignInData: EmailSignInData): Result<UserSession, Failure>
    suspend fun signInWithEmail(emailSignInData: EmailSignInData): Result<UserSession, Failure>
}