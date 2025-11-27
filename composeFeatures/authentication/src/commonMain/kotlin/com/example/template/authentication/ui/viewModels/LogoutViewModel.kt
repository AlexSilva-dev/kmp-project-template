package com.example.template.authentication.ui.viewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.template.app.ui.ui.viewModels.BaseState
import com.example.template.authentication.domain.useCases.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent

data class LogoutViewModelData(
    val logoutState: BaseState<Unit> = BaseState.Idle
)
class LogoutViewModel(
    private val logoutUseCase: LogoutUseCase,
    private val _logoutViewModelData: MutableStateFlow<LogoutViewModelData>
    = MutableStateFlow(LogoutViewModelData())
) : ViewModel(), KoinComponent {

    val logoutViewModelData = this._logoutViewModelData.asStateFlow()

    fun logout() {
        viewModelScope.launch {
            this@LogoutViewModel._logoutViewModelData.update {
                it.copy(
                    logoutState = BaseState.Loading
                )
            }
            this@LogoutViewModel.logoutUseCase.execute()
            this@LogoutViewModel._logoutViewModelData.update {
                it.copy(
                    logoutState = BaseState.Success(Unit)
                )
            }
        }
    }
}