package com.example.template.authentication.ui.viewModels

import cocoapods.GoogleSignIn.GIDGoogleUser
import cocoapods.GoogleSignIn.GIDSignIn
import com.example.template.app.ui.ui.viewModels.BaseState
import com.example.template.auth.api.entities.GoogleAuthorization
import com.example.template.authentication.domain.client.NativeGoogleSignInProvider
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import platform.UIKit.UIViewController
import platform.darwin.nil

class NativeGoogleSignInProviderImpl: NativeGoogleSignInProvider {
    @OptIn(ExperimentalForeignApi::class)
    override suspend fun signIn(context: Any): StateFlow<BaseState<GoogleAuthorization>> {
        val _loginState = MutableStateFlow<BaseState<GoogleAuthorization>>(
            BaseState.Loading
        )
        // Garantimos que o que recebemos é de fato um UIViewController
        val presentingViewController = context as? UIViewController
        if (presentingViewController == null) {
            // TODO: Colocar log de erro aqui
            _loginState.value = BaseState.Error("Contexto de UI (UIViewController) inválido.")
            return _loginState.asStateFlow()
        }


        // Usamos suspendCancellableCoroutine para "traduzir" o callback do Swift para coroutine

        GIDSignIn.sharedInstance.signInWithPresentingViewController(
            presentingViewController = presentingViewController
        ) { GIDSignInResult, NSErrors ->

            if (NSErrors != nil) {
                GoogleSignInResult.Error(NSErrors?.localizedDescription ?: "")
                return@signInWithPresentingViewController
            }


            val user: GIDGoogleUser? = GIDSignInResult?.user
            val token: String? = user?.idToken?.tokenString
            if (token.isNullOrEmpty() || user == null) {
                // TODO: log de erro aqui
                _loginState.value = BaseState.Error("idToken não encontrado no resultado.")
                return@signInWithPresentingViewController
            }
            val userInfo = GoogleAuthorization(
                token = token,
            )
            _loginState.value = BaseState.Success(userInfo)
        }
        return _loginState.asStateFlow()
    }

}