package com.example.android6sem.data.model

import kotlinx.serialization.Serializable

@Serializable
data class NobelResponse(
    val nobelPrizes: List<NobelPrizeDto>,
    val meta: MetaDto? = null
)

@Serializable
data class MetaDto(
    val offset: Int,
    val limit: Int,
    val count: Int
)