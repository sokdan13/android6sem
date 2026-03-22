package com.example.android6sem.domain.repository

import com.example.android6sem.domain.model.User

interface UserRepository {

    suspend fun login(username: String, password: String): String

    suspend fun getUsers(): List<User>

    suspend fun getUserDetail(id: Int): User

    suspend fun logout()
}