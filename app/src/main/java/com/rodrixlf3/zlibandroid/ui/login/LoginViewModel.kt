package com.rodrixlf3.zlibandroid.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rodrixlf3.zlibandroid.AppContainer
import com.rodrixlf3.zlibandroid.data.remote.EapiException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class LoginViewModel(container: AppContainer) : ViewModel() {

    private val client = container.eapiClient

    val domain = MutableStateFlow(client.domain)
    val email = MutableStateFlow("")
    val password = MutableStateFlow("")

    private val _uiState = MutableStateFlow<LoginUiState>(LoginUiState.Idle)
    val uiState: StateFlow<LoginUiState> = _uiState

    fun onLogin() {
        _uiState.value = LoginUiState.Loading
        viewModelScope.launch {
            try {
                client.login(domain.value, email.value, password.value)
                _uiState.value = LoginUiState.Success
            } catch (e: EapiException) {
                _uiState.value = LoginUiState.Error(e.message ?: "login failed")
            } catch (e: Exception) {
                _uiState.value = LoginUiState.Error(e.message ?: e.javaClass.simpleName)
            }
        }
    }
}

sealed interface LoginUiState {
    data object Idle : LoginUiState
    data object Loading : LoginUiState
    data object Success : LoginUiState
    data class Error(val message: String) : LoginUiState
}
