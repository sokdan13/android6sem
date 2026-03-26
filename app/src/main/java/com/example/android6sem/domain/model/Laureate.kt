package com.example.android6sem.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Laureate(
    val id: Int,
    val fullname: String,
    val motivation: String
)