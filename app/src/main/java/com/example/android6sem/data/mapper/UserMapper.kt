package com.example.android6sem.data.mapper

import com.example.android6sem.data.dto.UserDto
import com.example.android6sem.domain.model.User

fun UserDto.toDomain(): User {
    return User(
        id = id,
        firstName = firstName,
        lastName = lastName,
        username = username,
        email = email,
        image = image
    )
}