package com.example.android6sem.presentation.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android6sem.domain.usecase.LoginUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}

class LoginViewModel(
    private val loginUseCase: LoginUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<LoginState>(LoginState.Idle)
    val state: StateFlow<LoginState> = _state

    fun login(username: String, password: String) {

        if (username.isBlank() || password.isBlank()) {
            _state.value = LoginState.Error("Введите логин и пароль")
            return
        }

        viewModelScope.launch {

            _state.value = LoginState.Loading

            try {

                loginUseCase(username, password)

                _state.value = LoginState.Success

            } catch (e: Exception) {

                _state.value = LoginState.Error(
                    "Неверные данные или ошибка сети"
                )
            }
        }
    }
}