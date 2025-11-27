package com.example.template.authentication.ui.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.app.ui.ui.viewModels.BaseState
import com.example.template.authentication.domain.entities.EmailSignInData
import com.example.template.authentication.domain.useCases.SignInWithEmailUseCase
import com.example.template.shared.app.domain.entities.Failure
import com.example.template.shared.app.domain.entities.Result
import com.example.template.shared.authentication.domain.entities.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

data class SignInViewModelData(
    val email: String = "",
    val password: String = "",
    val loginState: BaseState<Unit> = BaseState.Idle,
    val showEmailNotConfirmedMessage: Boolean = false,
)

class SignInViewModel(
    private val signInWithEmailUseCase: SignInWithEmailUseCase,
) : ViewModel(), KoinComponent {

    private val _loginData = MutableStateFlow(SignInViewModelData())
    val loginData: StateFlow<SignInViewModelData> = _loginData.asStateFlow()

    fun onEmailChange(newEmail: String) {
        _loginData.update { it.copy(email = newEmail) }
    }

    fun onPasswordChange(newPassword: String) {
        _loginData.update { it.copy(password = newPassword) }
    }

    fun onLoginClick() {
        viewModelScope.launch {
            _loginData.update { it.copy(loginState = BaseState.Loading) }

            val result = signInWithEmailUseCase.execute(
                EmailSignInData(
                    email = _loginData.value.email,
                    password = _loginData.value.password
                )
            )

            when (result) {
                is Result.Success -> {
                    val userSession = result.data
                    if (userSession.emailVerified) {
                        _loginData.update { it.copy(loginState = BaseState.Success(Unit)) }
                    } else {
                        _loginData.update {
                            it.copy(
                                loginState = BaseState.Idle,
                                showEmailNotConfirmedMessage = true
                            )
                        }
                    }
                }
                is Result.Failure -> {
                    val errorMessage = when (result.error) {
                        is Failure.UnauthorizedError -> "Invalid credentials. Please try again."
                        is Failure.ServerError -> (result.error as Failure.ServerError).message ?: "Server error"
                        else -> "An unknown error occurred."
                    }
                    _loginData.update { it.copy(loginState = BaseState.Error(errorMessage)) }
                }
            }
        }
    }

    fun onConfirmationMessageDismissed() {
        _loginData.update { it.copy(showEmailNotConfirmedMessage = false) }
    }

    fun onResetLoginState() {
        _loginData.update { it.copy(loginState = BaseState.Idle) }
    }

    fun onLoginWithGoogle() {
        this._loginData.update {
            it.copy(
                loginState = BaseState.Success(data = Unit)
            )
        }
    }
}