package com.example.template.authentication.infrastructure.repositories

import com.example.template.authentication.domain.entities.EmailSignInData
import com.example.template.authentication.domain.ports.AuthenticationRepository
import com.example.template.authentication.infrastructure.dataSources.AuthenticationDataSource
import com.example.template.shared.app.domain.entities.Failure
import com.example.template.shared.app.domain.entities.Result
import com.example.template.shared.authentication.domain.entities.UserSession

class AuthenticationRepositoryImpl(
    private val authenticationDataSource: AuthenticationDataSource
) : AuthenticationRepository {
    override suspend fun signUpWithEmail(emailSignInData: EmailSignInData): Result<UserSession, Failure> {
        return try {
            authenticationDataSource.signUpWithEmail(
                emailSignInData = emailSignInData
            )
        } catch (e: Exception) {
            println(e.message)
            Result.Failure(Failure.UnknownError(e))
        }
    }

    override suspend fun signInWithEmail(signInData: EmailSignInData): Result<UserSession, Failure> {
        return try {
            authenticationDataSource.signInWithEmail(
                emailSignInData = signInData
            )
        } catch (e: Exception) {
            println(e.message)
            Result.Failure(Failure.UnknownError(e))
        }
    }

    override suspend fun logout(): Result<Unit, Failure> {
        return try {
            authenticationDataSource.logout()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(Failure.UnknownError(e))
        }
    }
}