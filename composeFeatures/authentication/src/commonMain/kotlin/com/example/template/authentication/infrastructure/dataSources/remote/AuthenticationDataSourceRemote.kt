package com.example.template.authentication.infrastructure.dataSources.remote

import com.example.template.authentication.domain.entities.EmailSignInData
import com.example.template.authentication.infrastructure.dataSources.AuthenticationDataSource
import com.example.template.shared.app.domain.entities.Failure
import com.example.template.shared.app.domain.entities.Result
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.exceptions.RestException
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.time.ExperimentalTime
import com.example.template.shared.authentication.domain.entities.UserSession as DomainUserSession

class AuthenticationDataSourceRemote(
    private val supabaseClient: SupabaseClient
) : AuthenticationDataSource {
    override suspend fun logout() {
        supabaseClient.auth.clearSession()
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun signUpWithEmail(emailSignInData: EmailSignInData): Result<DomainUserSession, Failure> {
        return try {
            val result: UserInfo? = supabaseClient.auth.signUpWith(Email) {
                this.email = emailSignInData.email
                this.password = emailSignInData.password
                this.data = buildJsonObject {
                    emailSignInData.fullName?.let {
                        put("full_name", it.trim())
                    }
                }
            }
            if (result == null) {
                return Result.Failure(Failure.ServerError(400, "User already registered"))
            }
            Result.Success(
                DomainUserSession(
                    id = result.id,
                    email = result.email ?: "",
                    provider = "email",
                    emailVerified = result.emailConfirmedAt != null,
                )
            )
        } catch (e: RestException) {
            if (e.message?.contains("User already registered") == true) {
                Result.Failure(Failure.ServerError(400, "User already registered"))
            } else {
                Result.Failure(Failure.ServerError(e.statusCode, e.message ?: "An unknown auth error occurred"))
            }
        } catch (e: Exception) {
            Result.Failure(Failure.UnknownError(e))
        }
    }

    @OptIn(ExperimentalTime::class)
    override suspend fun signInWithEmail(emailSignInData: EmailSignInData): Result<DomainUserSession, Failure> {
        return try {
            supabaseClient.auth.signInWith(Email) {
                this.email = emailSignInData.email
                this.password = emailSignInData.password
            }
            val user = supabaseClient.auth.currentUserOrNull()
                ?: return Result.Failure(Failure.UnknownError(Exception("User not found after sign in")))

            Result.Success(
                DomainUserSession(
                    id = user.id,
                    email = user.email ?: "",
                    provider = "email",
                    emailVerified = user.emailConfirmedAt != null,
                )
            )
        } catch (e: RestException) {
            when {
                e.statusCode == 400 && e.message?.contains("Email not confirmed") == true -> {
                    Result.Failure(Failure.ServerError(400, "Email not confirmed"))
                }
                e.statusCode == 400 && e.message?.contains("Invalid login credentials") == true -> {
                    Result.Failure(Failure.UnauthorizedError)
                }
                else -> {
                    Result.Failure(Failure.ServerError(e.statusCode, e.message ?: "An unknown auth error occurred"))
                }
            }
        } catch (e: Exception) {
            Result.Failure(Failure.UnknownError(e))
        }
    }
}