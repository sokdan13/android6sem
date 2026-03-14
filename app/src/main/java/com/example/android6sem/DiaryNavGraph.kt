package com.example.android6sem.navigation

import DiaryEntry
import androidx.compose.runtime.*
import androidx.activity.compose.BackHandler
import com.example.android6sem.DiaryEntryScreen
import com.example.android6sem.DiaryListScreen
import com.example.android6sem.DiaryViewModel


sealed class DiaryScreen {
    object List : DiaryScreen()
    object AddEntry : DiaryScreen()
    data class EditEntry(val entry: DiaryEntry) : DiaryScreen()
}

@Composable
fun DiaryNavGraph(
    viewModel: DiaryViewModel
) {
    var currentScreen by remember { mutableStateOf<DiaryScreen>(DiaryScreen.List) }

    BackHandler(
        enabled = currentScreen != DiaryScreen.List
    ) {
        currentScreen = DiaryScreen.List
    }

    when (currentScreen) {
        is DiaryScreen.List -> {
            DiaryListScreen(
                viewModel = viewModel,
                onAddClick = { currentScreen = DiaryScreen.AddEntry },
                onEntryClick = { entry -> currentScreen = DiaryScreen.EditEntry(entry) }
            )
        }
        is DiaryScreen.AddEntry -> {
            DiaryEntryScreen(
                viewModel = viewModel,
                entryToEdit = null,
                onClose = { currentScreen = DiaryScreen.List }
            )
        }
        is DiaryScreen.EditEntry -> {
            val entry = (currentScreen as DiaryScreen.EditEntry).entry
            DiaryEntryScreen(
                viewModel = viewModel,
                entryToEdit = entry,
                onClose = { currentScreen = DiaryScreen.List }
            )
        }
    }
}