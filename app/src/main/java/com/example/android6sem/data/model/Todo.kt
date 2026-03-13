package com.example.android6sem.data.model

data class Todo(
    val id: Int = 0,
    val title: String,
    val description: String?,
    val isCompleted: Boolean
)