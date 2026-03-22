package com.example.android6sem.domain.usecase

import com.example.android6sem.domain.model.User
import com.example.android6sem.domain.repository.UserRepository

class GetUserDetailUseCase(
    private val repository: UserRepository
) {

    suspend operator fun invoke(id: Int): User {
        return repository.getUserDetail(id)
    }
}