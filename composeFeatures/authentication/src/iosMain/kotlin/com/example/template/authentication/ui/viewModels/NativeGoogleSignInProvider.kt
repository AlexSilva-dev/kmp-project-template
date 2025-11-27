package com.example.template.authentication.domain.client

import com.example.template.app.ui.ui.viewModels.BaseState
import com.example.template.auth.api.entities.GoogleAuthorization
import kotlinx.coroutines.flow.StateFlow

/**
 * Data class to hold credentials obtained from a successful Google Sign-In.
 */
data class GoogleUserCredentials(val idToken: String, val email: String?, val name: String?)

/**
 * Interface for platform-specific Google Sign-In client that abstracts
 * the native library interaction. This interface is designed to be implemented
 * on each platform that supports Google Sign-In, allowing the common code
 * to remain decoupled from native library details.
 */
interface NativeGoogleSignInProvider {
    suspend fun signIn(context: Any): StateFlow<BaseState<GoogleAuthorization>>
}
