package com.example.android6sem.presentation.ui.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.android6sem.data.model.TodoEntity
import androidx.compose.ui.graphics.Color

@Composable
fun TodoItem(
    todo: TodoEntity,
    coloredCompleted: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit
) {

    val backgroundColor =
        if (todo.isCompleted && coloredCompleted)
            Color(0xFFDFF5E1)
        else
            Color.Transparent

    Card(
        modifier = Modifier
            .padding(8.dp)
            .fillMaxWidth()
            .clickable { onClick() },

        shape = RoundedCornerShape(12.dp)
    ) {

        Row(
            modifier = Modifier
                .background(backgroundColor)
                .padding(16.dp),

            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Checkbox(
                checked = todo.isCompleted,
                onCheckedChange = { onToggle() },
                modifier = Modifier.padding(end = 8.dp)
            )

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    text = todo.title,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration =
                        if (todo.isCompleted)
                            TextDecoration.LineThrough
                        else
                            null
                )

                todo.description?.let {

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodyMedium,
                        textDecoration =
                            if (todo.isCompleted)
                                TextDecoration.LineThrough
                            else
                                null
                    )

                }

            }

            IconButton(
                onClick = onDelete
            ) {

                Icon(Icons.Default.Delete, null)

            }

        }

    }

}