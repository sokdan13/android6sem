package com.example.android6sem

import DiaryEntry
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiaryEntryScreen(
    viewModel: DiaryViewModel,
    entryToEdit: DiaryEntry?,
    onClose: () -> Unit
) {
    var title by remember { mutableStateOf(entryToEdit?.title ?: "") }
    var content by remember { mutableStateOf(entryToEdit?.content ?: "") }
    val isLoading by viewModel.isLoading.collectAsState()

    val isEditing = entryToEdit != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Редактирование" else "Новая запись") },
                navigationIcon = {
                    IconButton(onClick = onClose) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    if (isEditing) {
                        IconButton(
                            onClick = {
                                entryToEdit?.let {
                                    viewModel.deleteEntry(it) { success ->
                                        if (success) onClose()
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Удалить")
                        }
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Заголовок (необязательно)") },
                            placeholder = { Text("Введите заголовок записи") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OutlinedTextField(
                            value = content,
                            onValueChange = { content = it },
                            label = { Text("Текст записи") },
                            placeholder = { Text("Что у вас нового?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 200.dp),
                            minLines = 8,
                            maxLines = 15
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = {
                                if (isEditing) {
                                    viewModel.updateEntry(
                                        oldFileName = entryToEdit.fileName,
                                        title = title,
                                        content = content
                                    ) { updatedEntry ->
                                        if (updatedEntry != null) onClose()
                                    }
                                } else {
                                    viewModel.saveEntry(title, content) { newEntry ->
                                        if (newEntry != null) onClose()
                                    }
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = content.isNotBlank() && !isLoading
                        ) {
                            if (isLoading) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(24.dp),
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                            } else {
                                Icon(Icons.Default.Check, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isEditing) "Обновить запись" else "Сохранить запись")
                            }
                        }
                    }
                }
            }
        }
    }
}