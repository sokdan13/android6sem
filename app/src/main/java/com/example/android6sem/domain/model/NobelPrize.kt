package com.example.android6sem.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class NobelPrize(

    val year: Int,

    val category: String,

    val laureates: List<Laureate>,


)