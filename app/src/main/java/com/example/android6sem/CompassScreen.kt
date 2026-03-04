package com.example.android6sem


import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@Composable
fun CompassScreen(viewModel: CompassViewModel) {
    val azimuth by viewModel.azimuth.observeAsState(0f)
    val hasSensors by viewModel.hasSensors.observeAsState(false)
    val errorMessage by viewModel.errorMessage.observeAsState()

    val animatedRotation = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    // Анимируем поворот стрелки
    LaunchedEffect(azimuth) {
        scope.launch {
            animatedRotation.animateTo(
                azimuth,
                animationSpec = tween(
                    durationMillis = 500,
                    easing = FastOutSlowInEasing
                )
            )
        }
    }

    // Управление жизненным циклом
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    viewModel.registerSensors()
                }
                Lifecycle.Event.ON_PAUSE -> {
                    viewModel.unregisterSensors()
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF121212)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(16.dp)
        ) {
            // Заголовок
            Text(
                text = "КОМПАС",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(top = 16.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            if (hasSensors && errorMessage == null) {
                // Компас
                CompassView(
                    rotation = animatedRotation.value,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .aspectRatio(1f)
                )

                Spacer(modifier = Modifier.height(32.dp))

                // Азимут
                Text(
                    text = "Азимут: ${azimuth.roundToInt()}°",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )

                Text(
                    text = viewModel.getDirectionName(azimuth),
                    fontSize = 18.sp,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 8.dp)
                )
            } else {
                // Сообщение об ошибке
                Text(
                    text = errorMessage ?: "Устройство не поддерживает датчик ориентации",
                    fontSize = 20.sp,
                    color = Color.Red,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(24.dp)
                )
            }

            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun CompassView(rotation: Float, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.minDimension / 2
        val strokeWidth = size.minDimension / 50f

        // Рисуем круг компаса
        drawCircle(
            color = Color(0xFF2A2A2A),
            radius = radius,
            center = center,
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
        )

        // Рисуем деления по кругу
        for (i in 0..3) {
            val angle = Math.toRadians((i * 90 - rotation).toDouble())
            val startX = center.x + (radius * 0.85f * Math.sin(angle)).toFloat()
            val startY = center.y - (radius * 0.85f * Math.cos(angle)).toFloat()
            val endX = center.x + (radius * 0.95f * Math.sin(angle)).toFloat()
            val endY = center.y - (radius * 0.95f * Math.cos(angle)).toFloat()

            drawLine(
                color = Color.White,
                start = Offset(startX, startY),
                end = Offset(endX, endY),
                strokeWidth = strokeWidth
            )
        }

        // Рисуем стрелку
        rotate(rotation, center) {
            // Северная часть (красная)
            drawLine(
                color = Color.Red,
                start = center,
                end = Offset(center.x, center.y - radius * 0.8f),
                strokeWidth = strokeWidth * 3
            )

            // Южная часть (серая)
            drawLine(
                color = Color.Gray,
                start = center,
                end = Offset(center.x, center.y + radius * 0.8f),
                strokeWidth = strokeWidth * 3
            )

            // Буква N
            drawContext.canvas.nativeCanvas.apply {
                val text = "N"
                val paint = android.graphics.Paint().apply {
                    color = android.graphics.Color.WHITE
                    textSize = radius * 0.3f
                    textAlign = android.graphics.Paint.Align.CENTER
                    isFakeBoldText = true
                }
                drawText(
                    text,
                    center.x,
                    center.y - radius * 0.95f,
                    paint
                )
            }
        }
    }
}