package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.platform.LocalContext

@Composable
fun CompassScreen(
    viewModel: CompassViewModel = viewModel()
) {
    val context = LocalContext.current
    val azimuth by viewModel.azimuth.collectAsStateWithLifecycle()

    val compassSensor = remember {
        CompassSensor(context) {
            viewModel.updateAzimuth(it)
        }
    }

    val animatedRotation by animateFloatAsState(
        targetValue = -azimuth,
        animationSpec = tween(300),
        label = ""
    )

    DisposableEffect(Unit) {
        if (compassSensor.hasSensor()) {
            compassSensor.start()
        }
        onDispose {
            compassSensor.stop()
        }
    }

    if (!compassSensor.hasSensor()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Устройство не поддерживает датчик ориентации",
                color = Color.Red,
                fontSize = 20.sp
            )
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(Modifier.height(32.dp))

        Text(
            text = "Компас",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(Modifier.height(32.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .aspectRatio(1f),
            contentAlignment = Alignment.Center
        ) {

            Canvas(modifier = Modifier.fillMaxSize()) {

                val radius = size.minDimension / 2
                val center = this.center

                drawCircle(
                    color = Color.DarkGray,
                    radius = radius,
                    center = center
                )

                drawContext.canvas.save()
                drawContext.canvas.rotate(
                    animatedRotation,
                    center.x,
                    center.y
                )

                // Север (красный)
                drawLine(
                    color = Color.Red,
                    start = center,
                    end = Offset(center.x, center.y - radius * 0.8f),
                    strokeWidth = 8f
                )

                // Юг (серый)
                drawLine(
                    color = Color.LightGray,
                    start = center,
                    end = Offset(center.x, center.y + radius * 0.8f),
                    strokeWidth = 8f
                )

                drawContext.canvas.restore()
            }

            Text(
                text = "N",
                color = Color.White,
                fontSize = 20.sp,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }

        Spacer(Modifier.height(32.dp))

        Text(
            text = "Азимут: ${azimuth.toInt()}°",
            color = Color.White,
            fontSize = 22.sp
        )
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompassScreen()
        }
    }
}