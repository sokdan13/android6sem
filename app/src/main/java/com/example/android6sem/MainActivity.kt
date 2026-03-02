package com.example.android6sem


import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                AnimalFactsScreen()
            }
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun AnimalFactsScreen(viewModel: AnimalFactsViewModel = viewModel()) {
    val factState by viewModel.factState.collectAsState()
    val lastFact by viewModel.lastFact.collectAsState()

    var showAnimation by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Заголовок
        Text(
            text = "🐾 Факты о животных 🐾",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 24.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Анимированная карточка с фактом
        AnimatedContent(
            targetState = factState,
            transitionSpec = {
                fadeIn(animationSpec = tween(500)) with
                        fadeOut(animationSpec = tween(500))
            },
            modifier = Modifier.weight(1f)
        ) { state ->
            when (state) {
                is FactState.Idle -> {
                    FactCard(
                        fact = AnimalFact(0, "Нажмите кнопку, чтобы получить факт!", "Приветствие"),
                        isLoading = false
                    )
                }
                is FactState.Loading -> {
                    FactCard(
                        fact = null,
                        isLoading = true
                    )
                }
                is FactState.Success -> {
                    LaunchedEffect(Unit) {
                        showAnimation = true
                        delay(500)
                        showAnimation = false
                    }
                    FactCard(
                        fact = state.fact,
                        isLoading = false,
                        animate = showAnimation
                    )
                }
                is FactState.Error -> {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(8.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "❌ ${state.message}",
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Кнопка генерации факта
        Button(
            onClick = {
                viewModel.generateNewFact()
                showAnimation = true
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = factState !is FactState.Loading
        ) {
            if (factState is FactState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Загрузка...")
            } else {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Новый факт!")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Индикатор количества фактов
        Text(
            text = "Всего 15 удивительных фактов",
            fontSize = 14.sp,
            color = Color.Gray
        )
    }
}

@Composable
fun FactCard(
    fact: AnimalFact?,
    isLoading: Boolean,
    animate: Boolean = false
) {
    val animatedScale by animateFloatAsState(
        targetValue = if (animate) 1.05f else 1f,
        animationSpec = tween(500)
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.6f)
            .padding(8.dp)
            .scale(animatedScale),
        elevation = CardDefaults.cardElevation(8.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        if (isLoading) {
            // Анимированная загрузка
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp),
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Ищем интересный факт...",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        } else if (fact != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                // Категория факта
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                    modifier = Modifier.padding(bottom = 16.dp)
                ) {
                    Text(
                        text = fact.category,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Текст факта
                Text(
                    text = fact.text,
                    fontSize = 20.sp,
                    lineHeight = 28.sp,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .wrapContentHeight(Alignment.CenterVertically)
                )

                // Номер факта
                Text(
                    text = "Факт #${fact.id}",
                    fontSize = 14.sp,
                    color = Color.Gray,
                    modifier = Modifier.align(Alignment.End)
                )
            }
        }
    }
}