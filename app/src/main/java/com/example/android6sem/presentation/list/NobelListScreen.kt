package com.example.android6sem.presentation.list

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.android6sem.domain.model.NobelPrize

@Composable
fun NobelListScreen(
    state: NobelState,
    year: String,
    category: String,
    onYearChange: (String) -> Unit,
    onCategoryChange: (String) -> Unit,
    onFilterClick: () -> Unit,
    onItemClick: (NobelPrize) -> Unit,
    onRetry: () -> Unit
) {
    val displayCategories = CategoryMapping.getDisplayCategories()
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Нобелевские премии",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(Modifier.height(16.dp))

        Row {
            OutlinedTextField(
                value = year,
                onValueChange = onYearChange,
                label = { Text("Год") },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Год") }
            )

            Spacer(Modifier.width(8.dp))

            Box(modifier = Modifier.weight(1f)) {
                OutlinedButton(
                    onClick = { expanded = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        if (category.isEmpty()) "Выберите категорию"
                        else category.replaceFirstChar { it.uppercase() }
                    )
                }

                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Все категории") },
                        onClick = {
                            onCategoryChange("")
                            expanded = false
                        }
                    )

                    displayCategories.forEach { categoryName ->
                        DropdownMenuItem(
                            text = { Text(categoryName.replaceFirstChar { it.uppercase() }) },
                            onClick = {
                                onCategoryChange(categoryName)
                                expanded = false
                            }
                        )
                    }
                }
            }

            Spacer(Modifier.width(8.dp))

            Button(onClick = onFilterClick) {
                Text("Применить")
            }
        }

        Spacer(Modifier.height(16.dp))

        when (state) {
            is NobelState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is NobelState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(16.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onRetry) {
                            Text("Повторить")
                        }
                    }
                }
            }

            is NobelState.Success -> {
                if (state.list.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Нет данных по указанным критериям",
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(onClick = onRetry) {
                                Text("Сбросить фильтры")
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(state.list) { prize ->
                            NobelPrizeCard(prize, onItemClick)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NobelPrizeCard(
    prize: NobelPrize,
    onClick: (NobelPrize) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(prize) },
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE7E7EB)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = "${prize.year} — ${prize.category.replaceFirstChar { it.uppercase() }}",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(Modifier.height(8.dp))

            Text(
                text = "Лауреаты: ${prize.laureates.joinToString { it.fullname }}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(4.dp))

//            Text(
//                text = prize.motivation.take(100) + if (prize.motivation.length > 100) "..." else "",
//                style = MaterialTheme.typography.bodySmall,
//                color = MaterialTheme.colorScheme.onSurfaceVariant
//            )
        }
    }
}