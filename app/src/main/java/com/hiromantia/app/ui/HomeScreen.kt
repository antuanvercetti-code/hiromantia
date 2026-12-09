package com.hiromantia.app.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.hiromantia.app.data.HistoryStore
import com.hiromantia.app.data.PalmData

@Composable
fun HomeScreen(onOpen: (Screen) -> Unit) {
    val context = LocalContext.current
    val historyCount = remember { HistoryStore.load(context).size }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "🖐",
            fontSize = 56.sp,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Text(
            text = "Читайте ладонь",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Text(
            text = "Справочник по линиям и холмам, опросник и разметка собственного снимка ладони.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        MenuCard(
            symbol = "📖",
            title = "Справочник",
            subtitle = "${PalmData.lines.size} линий и ${PalmData.mounts.size} холмов: где искать и что означают",
            onClick = { onOpen(Screen.Reference) }
        )
        MenuCard(
            symbol = "❓",
            title = "Опросник",
            subtitle = "Ответьте на вопросы о своей ладони и получите разбор",
            onClick = { onOpen(Screen.Quiz) }
        )
        MenuCard(
            symbol = "📷",
            title = "Фото ладони",
            subtitle = "Сделайте снимок и отметьте линии пальцем",
            onClick = { onOpen(Screen.Photo) }
        )
        MenuCard(
            symbol = "📜",
            title = "История",
            subtitle = if (historyCount == 0) "Здесь появятся сохранённые разборы" else "Сохранено разборов: $historyCount",
            onClick = { onOpen(Screen.History) }
        )

        DisclaimerNote()
    }
}

@Composable
private fun MenuCard(symbol: String, title: String, subtitle: String, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = symbol, fontSize = 32.sp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
