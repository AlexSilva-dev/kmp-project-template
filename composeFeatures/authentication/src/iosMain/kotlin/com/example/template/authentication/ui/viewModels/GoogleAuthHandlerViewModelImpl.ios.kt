package com.example.template.authentication.ui.viewModels

import com.example.template.app.ui.ui.viewModels.BaseState
import com.example.template.auth.api.entities.GoogleAuthorization
import com.example.template.authentication.domain.client.NativeGoogleSignInProvider
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.StateFlow

actual class GoogleAuthHandlerViewModelImpl(
    private val nativeGoogleSignInProvider: NativeGoogleSignInProvider
): GoogleAuthHandlerViewModel {
    @OptIn(ExperimentalForeignApi::class)
    actual override suspend fun signIn(context: Any): StateFlow<BaseState<GoogleAuthorization>> {
        return this.nativeGoogleSignInProvider.signIn(context = context)
    }
}
