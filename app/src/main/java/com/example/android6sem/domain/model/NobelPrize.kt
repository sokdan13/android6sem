package com.example.android6sem.domain.model

data class NobelPrize(

    val year: String,

    val category: String,

    val laureates: List<Laureate>,

    val motivation: String
)