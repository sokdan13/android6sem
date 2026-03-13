package com.example.android6sem.presentation.ui.screen

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.example.android6sem.data.model.TodoEntity
import com.example.android6sem.presentation.ui.component.TodoItem
import com.example.android6sem.presentation.viewmodel.TodoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoListScreen(
    viewModel: TodoViewModel,
    onAddClick: () -> Unit,
    onEditClick: (TodoEntity) -> Unit
) {
    val todos by viewModel.todos.collectAsState()
    val coloredCompleted by viewModel.coloredCompleted.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Мои задачи") },
                actions = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Цвет завершенных")
                        Switch(
                            checked = coloredCompleted,
                            onCheckedChange = { viewModel.setColoredCompleted(it) }
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Добавить")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding)
        ) {
            items(todos) { todo ->
                TodoItem(
                    todo = todo,
                    coloredCompleted = coloredCompleted,
                    onToggle = { viewModel.toggle(todo) },
                    onDelete = { viewModel.delete(todo) },
                    onClick = { onEditClick(todo) }
                )
            }
        }
    }
}