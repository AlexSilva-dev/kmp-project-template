package com.example.template.authentication.ui.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.app.ui.ui.viewModels.BaseState
import com.example.template.authentication.domain.entities.EmailSignInData
import com.example.template.authentication.domain.entities.EmailValidator
import com.example.template.authentication.domain.useCases.SignUpWithEmailUseCase
import com.example.template.shared.app.domain.entities.Failure
import com.example.template.shared.app.domain.entities.Result
import com.example.template.shared.authentication.domain.entities.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

data class SignUpWithEmailViewModelData(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val isPasswordStrong: Boolean = false,
    val isFormValid: Boolean = false,
    val signInState: BaseState<UserSession> = BaseState.Idle,
    val showConfirmationMessage: Boolean = false
)

class SignUpWithEmailViewModel(
    private val signUpWithEmailUseCase: SignUpWithEmailUseCase,
    private val _signUpWithEmailViewModelData: MutableStateFlow<SignUpWithEmailViewModelData> =
        MutableStateFlow(SignUpWithEmailViewModelData())
) : ViewModel(), KoinComponent {
    val signInViewModelData = this._signUpWithEmailViewModelData.asStateFlow()

    private fun validateData() {
        val data = _signUpWithEmailViewModelData.value
        val nameError = if (data.fullName.length < 2) "Nome muito curto" else null
        val emailError = if (!EmailValidator.isValid(data.email)) "Email inválido" else null
        val passwordError = if (!data.isPasswordStrong) "Senha fraca" else null
        val confirmPasswordError =
            if (data.password != data.confirmPassword) "As senhas não coincidem" else null

        _signUpWithEmailViewModelData.value = data.copy(
            nameError = nameError,
            emailError = emailError,
            passwordError = passwordError,
            confirmPasswordError = confirmPasswordError,
            isFormValid = nameError == null && emailError == null && passwordError == null && confirmPasswordError == null && data.confirmPassword.isNotEmpty()
        )
    }

    fun onUpdateName(name: String) {
        if (name.length > 80 || name.contains(Regex("[^a-zA-Z0-9 _-]"))) return

        _signUpWithEmailViewModelData.value = _signUpWithEmailViewModelData.value.copy(fullName = name)
        validateData()
    }

    fun onUpdateEmail(email: String) {
        val charSpecialRegex = Regex("[^a-zA-Z0-9._%+-@]")
        if (email.contains(charSpecialRegex)) return

        _signUpWithEmailViewModelData.value = _signUpWithEmailViewModelData.value.copy(email = email)
        validateData()
    }

    fun onUpdatePassword(password: String) {
        _signUpWithEmailViewModelData.value = _signUpWithEmailViewModelData.value.copy(password = password)
        validateData()
    }

    fun onUpdatePasswordStrength(isStrong: Boolean) {
        _signUpWithEmailViewModelData.value = _signUpWithEmailViewModelData.value.copy(isPasswordStrong = isStrong)
        validateData()
    }

    fun onUpdateConfirmPassword(confirmPassword: String) {
        _signUpWithEmailViewModelData.value = _signUpWithEmailViewModelData.value.copy(confirmPassword = confirmPassword)
        validateData()
    }

    fun onSignUp() {
        // Uma última validação antes de tentar o cadastro
        validateData()
        if (!_signUpWithEmailViewModelData.value.isFormValid) return

        viewModelScope.launch {
            _signUpWithEmailViewModelData.value =
                _signUpWithEmailViewModelData.value.copy(signInState = BaseState.Loading)

            val data = EmailSignInData(
                fullName = _signUpWithEmailViewModelData.value.fullName,
                email = _signUpWithEmailViewModelData.value.email,
                password = _signUpWithEmailViewModelData.value.password,
            )
            val result = signUpWithEmailUseCase.execute(emailSignInData = data)

            when (result) {
                is Result.Success -> {
                    val userSession = result.data
                    if (!userSession.emailVerified) {
                        // Show confirmation message and stop loading, but don't navigate yet
                        _signUpWithEmailViewModelData.value = _signUpWithEmailViewModelData.value.copy(
                            signInState = BaseState.Idle,
                            showConfirmationMessage = true
                        )
                    } else {
                        // Already verified, proceed to login/home
                        _signUpWithEmailViewModelData.value =
                            _signUpWithEmailViewModelData.value.copy(signInState = BaseState.Success(userSession))
                    }
                }

                is Result.Failure<*> -> {
                    val errorMessage = when (val error = result.error) {
                        is Failure.ServerError -> error.message
                        is Failure.UnknownError -> {
                            error.exception.printStackTrace()
                            error.exception.message
                        }
                        else -> "An unexpected error occurred"
                    }
                    _signUpWithEmailViewModelData.value =
                        _signUpWithEmailViewModelData.value.copy(
                            signInState = BaseState.Error(
                                message = errorMessage
                            )
                        )
                }
            }
        }
    }

    fun onConfirmationMessageDismissed() {
        _signUpWithEmailViewModelData.value = _signUpWithEmailViewModelData.value.copy(
            showConfirmationMessage = false
        )
    }

    fun onResetSignInState() {
        _signUpWithEmailViewModelData.value = _signUpWithEmailViewModelData.value.copy(signInState = BaseState.Idle)
    }
}

