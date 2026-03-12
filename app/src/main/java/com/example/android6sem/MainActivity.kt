package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.android6sem.ui.theme.Android6semTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {

            val viewModel: DiaryViewModel = viewModel()

            var screen by remember { mutableStateOf("list") }
            var selectedFile by remember { mutableStateOf<String?>(null) }

            if (screen == "list") {

                MainScreen(
                    viewModel,
                    onAdd = {
                        selectedFile = null
                        screen = "edit"
                    },
                    onOpen = {
                        selectedFile = it
                        screen = "edit"
                    }
                )

            } else {

                EditScreen(
                    viewModel = viewModel,
                    fileName = selectedFile,
                    onBack = { screen = "list" }
                )
            }
        }
    }
}

@Composable
fun MainScreen(
    viewModel: DiaryViewModel,
    onAdd: () -> Unit,
    onOpen: (String) -> Unit
) {

    val entries = viewModel.entries

    Scaffold(

        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Text("+")
            }
        }

    ) { padding ->

        if (entries.isEmpty()) {

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                Text("У вас пока нет записей")
                Text("Нажмите +, чтобы создать первую")

            }

        } else {

            LazyColumn(
                modifier = Modifier.padding(padding)
            ) {

                items(entries) { entry ->

                    var expanded by remember { mutableStateOf(false) }

                    Box {

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = {
                                        onOpen(entry.fileName)
                                    },
                                    onLongClick = {
                                        expanded = true
                                    }
                                )
                                .padding(16.dp)
                        ) {

                            Text(entry.title)
                            Spacer(Modifier.height(4.dp))
                            Text(entry.text)

                        }

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {

                            DropdownMenuItem(
                                text = { Text("Удалить") },
                                onClick = {
                                    viewModel.deleteEntry(entry.fileName)
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EditScreen(
    viewModel: DiaryViewModel,
    fileName: String?,
    onBack: () -> Unit
) {

    var title by remember { mutableStateOf("") }
    var text by remember { mutableStateOf("") }

    LaunchedEffect(fileName) {
        if (fileName != null) {
            text = viewModel.readEntry(fileName)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Заголовок") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            label = { Text("Текст") },
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        )

        Spacer(Modifier.height(16.dp))

        Row {

            Button(
                onClick = {
                    viewModel.saveEntry(title, text)
                    onBack()
                }
            ) {
                Text("Сохранить")
            }

            Spacer(Modifier.width(16.dp))

            Button(onClick = onBack) {
                Text("Назад")
            }
        }
    }
}