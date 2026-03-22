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
        return client.post("https://dummyjson.com/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }.body()
    }

    suspend fun getUsers(token: String): UsersResponseDto {
        return client.get("https://dummyjson.com/users") {
            header("Authorization", "Bearer $token")
        }.body()
    }

    suspend fun getUserById(id: Int, token: String): UserDto {
        return client.get("https://dummyjson.com/users/$id") {
            header("Authorization", "Bearer $token")
        }.body()
    }
}