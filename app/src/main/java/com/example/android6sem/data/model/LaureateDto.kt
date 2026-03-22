package com.example.android6sem.data.model

import kotlinx.serialization.Serializable

@Serializable
data class LaureateDto(
    val id: String,
    val knownName: NameDto? = null,
    val orgName: NameDto? = null,
    val motivation: MotivationDto? = null
)

@Serializable
data class NameDto(
    val en: String
)

@Serializable
data class MotivationDto(
    val en: String
)