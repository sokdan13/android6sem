package com.example.android6sem.data.local

import android.content.Context
import com.example.android6sem.data.model.TodoEntity
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

suspend fun importTodosIfNeeded(
    context: Context,
    dao: TodoDao
) {

    if (dao.getTodos().first().isNotEmpty()) return

    val json = context.assets
        .open("todos.json")
        .bufferedReader()
        .use { it.readText() }

    val todos = Gson().fromJson(
        json,
        Array<TodoEntity>::class.java
    )

    todos.forEach {
        dao.insert(it)
    }
}