package com.example.android6sem
// MainActivity.kt
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                CurrencyScreen()
            }
        }
    }
}

@Composable
fun CurrencyScreen(viewModel: CurrencyViewModel = viewModel()) {
    val currencyRate by viewModel.currencyRate.collectAsState()

    // Анимация пульсации при обновлении
    val pulseAnimation = rememberInfiniteTransition(label = "pulse")
    val scale by pulseAnimation.animateFloat(
        initialValue = 1f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Заголовок
        Text(
            text = "💵 USD → RUB 💶",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        // Основная карточка с курсом
        CurrencyCard(
            rate = currencyRate,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Время последнего обновления
        Text(
            text = "Последнее обновление: ${formatTimestamp(currencyRate.timestamp)}",
            fontSize = 14.sp,
            color = Color.Gray,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Кнопка обновления
        Button(
            onClick = { viewModel.refreshRate() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                Icons.Default.Refresh,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Обновить сейчас", fontSize = 18.sp)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Информация об автообновлении
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.secondaryContainer,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Курс обновляется автоматически каждые 5 секунд",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}


@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CurrencyCard(
    rate: CurrencyRate,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .shadow(8.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp)),
        colors = CardDefaults.cardColors(
            containerColor = getBackgroundColor(rate.trend)
        ),
        elevation = CardDefaults.cardElevation(8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Иконка тренда
            AnimatedContent(
                targetState = rate.trend,
                transitionSpec = {
                    fadeIn() with fadeOut() using SizeTransform(clip = false)
                },
                label = "trend_icon"
            ) { trend ->
                Icon(
                    imageVector = getTrendIcon(trend),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = getTrendColor(trend)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Значение курса - используем готовое отформатированное значение
            AnimatedContent(
                targetState = rate.value,
                transitionSpec = {
                    fadeIn(animationSpec = tween(300)) with
                            fadeOut(animationSpec = tween(300))
                },
                label = "value_animation"
            ) { value ->
                Text(
                    text = if (rate.formattedValue.isNotEmpty())
                        "${rate.formattedValue} ₽"
                    else
                        String.format(Locale.US, "%.2f ₽", value),
                    fontSize = 48.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Индикатор изменения
            if (rate.trend != CurrencyRate.Trend.NEUTRAL) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.White.copy(alpha = 0.2f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (rate.trend == CurrencyRate.Trend.UP)
                            Icons.Default.Check
                        else
                            Icons.Default.Close,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = Color.White
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (rate.trend == CurrencyRate.Trend.UP) "Растёт" else "Падает",
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
// Вспомогательные функции
private fun getBackgroundColor(trend: CurrencyRate.Trend): Color {
    return when (trend) {
        CurrencyRate.Trend.UP -> Color(0xFF4CAF50)  // Зеленый
        CurrencyRate.Trend.DOWN -> Color(0xFFF44336) // Красный
        CurrencyRate.Trend.NEUTRAL -> Color(0xFF2196F3) // Синий
    }
}

private fun getTrendIcon(trend: CurrencyRate.Trend): ImageVector {
    return when (trend) {
        CurrencyRate.Trend.UP -> Icons.Default.ArrowForward
        CurrencyRate.Trend.DOWN -> Icons.Default.ArrowForward
        CurrencyRate.Trend.NEUTRAL -> Icons.Default.ArrowForward
    }
}

private fun getTrendColor(trend: CurrencyRate.Trend): Color {
    return when (trend) {
        CurrencyRate.Trend.UP -> Color(0xFF4CAF50)
        CurrencyRate.Trend.DOWN -> Color(0xFFF44336)
        CurrencyRate.Trend.NEUTRAL -> Color.White
    }
}

private fun formatTimestamp(timestamp: Long): String {
    val date = Date(timestamp)
    val format = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return format.format(date)
}