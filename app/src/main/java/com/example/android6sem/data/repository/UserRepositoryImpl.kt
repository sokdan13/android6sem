package com.example.android6sem.data.repository

import com.example.android6sem.data.api.UserApi
import com.example.android6sem.data.datastore.TokenDataStore
import com.example.android6sem.data.dto.LoginRequestDto
import com.example.android6sem.data.mapper.toDomain
import com.example.android6sem.domain.model.User
import com.example.android6sem.domain.repository.UserRepository

class UserRepositoryImpl(
    private val api: UserApi,
    private val tokenStore: TokenDataStore
) : UserRepository {

    override suspend fun login(username: String, password: String): String {
        val response = api.login(LoginRequestDto(username, password))

        tokenStore.saveToken(response.accessToken)

        return response.accessToken
    }

    override suspend fun getUsers(): List<User> {
        return api.getUsers()
            .users
            .map { it.toDomain() }
    }

    override suspend fun getUserDetail(id: Int): User {
        return api.getUserById(id)
            .toDomain()
    }

    override suspend fun logout() {
        tokenStore.clearToken()
    }
}