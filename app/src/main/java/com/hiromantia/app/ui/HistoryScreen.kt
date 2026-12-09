package com.hiromantia.app.ui

import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.hiromantia.app.data.HistoryEntry
import com.hiromantia.app.data.HistoryStore
import com.hiromantia.app.data.loadBitmap
import java.io.File

@Composable
fun HistoryScreen() {
    val context = LocalContext.current
    val entries = remember {
        mutableStateListOf<HistoryEntry>().apply { addAll(HistoryStore.load(context)) }
    }
    var openId by rememberSaveable { mutableStateOf(-1L) }
    var confirmClear by remember { mutableStateOf(false) }

    if (entries.isEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = "📜", style = MaterialTheme.typography.displayMedium)
            Text(
                text = "Пока пусто. Сохраните разбор из опросника или фото с отмеченными линиями — он появится здесь.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp)
            )
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(entries, key = { it.id }) { entry ->
                HistoryCard(
                    entry = entry,
                    open = openId == entry.id,
                    onToggle = { openId = if (openId == entry.id) -1L else entry.id },
                    onDelete = {
                        HistoryStore.delete(context, entry.id)
                        entries.remove(entry)
                        if (openId == entry.id) openId = -1L
                    }
                )
            }
            item {
                TextButton(
                    onClick = { confirmClear = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Очистить историю") }
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("Очистить историю?") },
            text = { Text("Все сохранённые разборы и снимки будут удалены с устройства.") },
            confirmButton = {
                TextButton(onClick = {
                    HistoryStore.clear(context)
                    entries.clear()
                    openId = -1L
                    confirmClear = false
                }) { Text("Удалить") }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) { Text("Отмена") }
            }
        )
    }
}

@Composable
private fun HistoryCard(
    entry: HistoryEntry,
    open: Boolean,
    onToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current

    Card(
        onClick = onToggle,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = (if (entry.kind == "photo") "📷  " else "❓  ") + entry.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (open) "▲" else "▼",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (open) {
                val path = entry.imagePath
                if (path != null) {
                    val thumb = remember(path) { loadBitmap(context, Uri.fromFile(File(path)), 900) }
                    if (thumb != null) {
                        Image(
                            bitmap = thumb.asImageBitmap(),
                            contentDescription = "Сохранённое фото с разметкой",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }
                }
                Text(
                    text = entry.text.ifBlank { "Линии отмечены на снимке." },
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 12.dp)
                )
                TextButton(
                    onClick = onDelete,
                    modifier = Modifier.padding(top = 4.dp)
                ) { Text("Удалить") }
            }
        }
    }
}
