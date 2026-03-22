package com.example.android6sem.data.model

import kotlinx.serialization.Serializable

@Serializable
data class NobelPrizeDto(
    val awardYear: String,
    val category: CategoryDto,
    val laureates: List<LaureateDto>? = null
)

@Serializable
data class CategoryDto(
    val en: String
)