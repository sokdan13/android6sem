package com.example.android6sem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun CurrencyScreen(
    viewModel: CurrencyViewModel = viewModel()
) {
    val rate by viewModel.rate.collectAsStateWithLifecycle()
    val direction by viewModel.direction.collectAsStateWithLifecycle()
    val lastUpdateTime by viewModel.lastUpdateTime.collectAsStateWithLifecycle()

    val color = when (direction) {
        Direction.UP -> Color(0xFF2E7D32)
        Direction.DOWN -> Color(0xFFC62828)
        Direction.NONE -> Color.Black
    }
    val arrow = when (direction) {
        Direction.UP -> "↑"
        Direction.DOWN -> "↓"
        Direction.NONE -> "—"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "USD → RUB",
            fontSize = 20.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = String.format("%.2f", rate),
                fontSize = 48.sp,
                color = color
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = arrow,
                fontSize = 48.sp,
                color = color
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Последнее обновление: $lastUpdateTime",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.updateNow() },
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF2196F3),
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "Обновить сейчас",
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}



class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CurrencyScreen()
        }
    }
}