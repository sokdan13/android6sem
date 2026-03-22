package com.example.android6sem.domain.usecase

import com.example.android6sem.domain.repository.UserRepository

class LoginUseCase(
    private val repository: UserRepository
) {

    suspend operator fun invoke(
        username: String,
        password: String
    ) {
        repository.login(username, password)
    }
}