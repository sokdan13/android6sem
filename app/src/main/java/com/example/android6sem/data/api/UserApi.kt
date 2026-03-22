package com.example.android6sem.data.api

import com.example.android6sem.data.dto.LoginRequestDto
import com.example.android6sem.data.dto.LoginResponseDto
import com.example.android6sem.data.dto.UserDto
import com.example.android6sem.data.dto.UsersResponseDto
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import io.ktor.http.*

class UserApi(private val client: HttpClient) {

    suspend fun login(request: LoginRequestDto): LoginResponseDto {
        return client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getUsers(): UsersResponseDto {
        return client.get("/users").body()
    }

    suspend fun getUserById(id: Int): UserDto {
        return client.get("/users/$id").body()
    }
}