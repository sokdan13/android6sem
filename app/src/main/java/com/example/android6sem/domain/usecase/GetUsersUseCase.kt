package com.example.android6sem.domain.usecase

import com.example.android6sem.domain.model.User
import com.example.android6sem.domain.repository.UserRepository

class GetUsersUseCase(
    private val repository: UserRepository
) {

    suspend operator fun invoke(): List<User> {
        return repository.getUsers()
    }
}