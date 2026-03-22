package com.example.android6sem.presentation.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.android6sem.domain.model.User
import com.example.android6sem.domain.usecase.GetUserDetailUseCase
import com.example.android6sem.domain.usecase.LogoutUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class UserDetailViewModel(
    private val getUserDetail: GetUserDetailUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user

    fun loadUser(id: Int) {

        viewModelScope.launch {

            _user.value = getUserDetail(id)
        }
    }

    fun logout(onLogout: () -> Unit) {

        viewModelScope.launch {

            logoutUseCase()

            onLogout()
        }
    }
}