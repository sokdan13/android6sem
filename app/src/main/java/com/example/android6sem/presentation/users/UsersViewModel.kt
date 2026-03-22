package com.example.android6sem.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android6sem.domain.model.User
import com.example.android6sem.domain.usecase.GetUsersUseCase
import com.example.android6sem.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class UsersState {

    object Loading : UsersState()

    data class Success(
        val users: List<User>
    ) : UsersState()

    data class Error(
        val message: String
    ) : UsersState()
}

class UsersViewModel(
    private val getUsersUseCase: GetUsersUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _state = MutableStateFlow<UsersState>(UsersState.Loading)
    val state: StateFlow<UsersState> = _state

    init {
        loadUsers()
    }

    fun loadUsers() {

        viewModelScope.launch {

            _state.value = UsersState.Loading

            try {

                val users = getUsersUseCase()

                _state.value = UsersState.Success(users)

            } catch (e: Exception) {

                _state.value = UsersState.Error(
                    "Ошибка загрузки пользователей"
                )
            }
        }
    }
    fun logout(onLogout: () -> Unit) {

        viewModelScope.launch {

            logoutUseCase()

            onLogout()
        }
    }
}