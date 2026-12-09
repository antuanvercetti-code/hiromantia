package com.hiromantia.app.ui

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import com.hiromantia.app.data.DrawnStroke
import com.hiromantia.app.data.HistoryEntry
import com.hiromantia.app.data.HistoryStore
import com.hiromantia.app.data.PalmData
import com.hiromantia.app.data.formatDate
import com.hiromantia.app.data.loadBitmap
import com.hiromantia.app.data.renderAnnotated
import com.hiromantia.app.data.saveReadingImage
import java.io.File

@Composable
fun PhotoScreen() {
    val context = LocalContext.current

    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    val strokes = remember { mutableStateListOf<DrawnStroke>() }
    var current by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var selected by remember { mutableStateOf(PalmData.lines.first()) }
    var message by remember { mutableStateOf<String?>(null) }
    var cameraUri by remember { mutableStateOf<Uri?>(null) }
    var saved by remember { mutableStateOf(false) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    fun setBitmap(loaded: Bitmap?) {
        if (loaded == null) {
            message = "Не удалось открыть изображение"
        } else {
            bitmap = loaded
            strokes.clear()
            current = emptyList()
            saved = false
            message = null
        }
    }

    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val uri = cameraUri
        if (ok && uri != null) setBitmap(loadBitmap(context, uri))
    }
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) setBitmap(loadBitmap(context, uri))
    }

    fun launchCamera() {
        try {
            val dir = File(context.cacheDir, "camera").apply { mkdirs() }
            val file = File(dir, "palm_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            cameraUri = uri
            takePicture.launch(uri)
        } catch (e: Exception) {
            message = "Камера недоступна на этом устройстве"
        }
    }

    fun launchGallery() {
        try {
            pickImage.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } catch (e: Exception) {
            message = "Не удалось открыть галерею"
        }
    }

    val photo = bitmap

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (photo == null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Снимок ладони",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Сфотографируйте раскрытую ладонь при ровном свете: пальцы слегка расставлены, линии хорошо видны.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Приложение не распознаёт линии автоматически: вы отмечаете их пальцем на снимке, а справочник подсказывает толкование.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Button(onClick = { launchCamera() }, modifier = Modifier.fillMaxWidth()) {
                Text("📷  Сделать снимок")
            }
            OutlinedButton(onClick = { launchGallery() }, modifier = Modifier.fillMaxWidth()) {
                Text("🖼  Выбрать из галереи")
            }
        } else {
            val aspect = photo.width.toFloat() / photo.height.toFloat()

            fun normalize(o: Offset): Offset {
                val w = maxOf(boxSize.width, 1).toFloat()
                val h = maxOf(boxSize.height, 1).toFloat()
                return Offset((o.x / w).coerceIn(0f, 1f), (o.y / h).coerceIn(0f, 1f))
            }

            fun commitStroke() {
                if (current.size > 1) {
                    strokes.add(DrawnStroke(selected.color, selected.id, current))
                    saved = false
                }
                current = emptyList()
            }

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PalmData.lines.forEach { line ->
                    FilterChip(
                        selected = selected.id == line.id,
                        onClick = { selected = line },
                        label = { Text(line.title) },
                        leadingIcon = {
                            Box(
                                Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(line.color)
                            )
                        }
                    )
                }
            }

            Text(
                text = "${selected.title}: ${selected.location}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(aspect)
                    .clip(RoundedCornerShape(12.dp))
                    .onSizeChanged { boxSize = it }
            ) {
                Image(
                    bitmap = photo.asImageBitmap(),
                    contentDescription = "Фото ладони",
                    modifier = Modifier.matchParentSize(),
                    contentScale = ContentScale.FillBounds
                )
                Canvas(
                    modifier = Modifier
                        .matchParentSize()
                        .pointerInput(selected.id) {
                            detectDragGestures(
                                onDragStart = { start -> current = listOf(normalize(start)) },
                                onDrag = { change, _ ->
                                    change.consume()
                                    current = current + normalize(change.position)
                                },
                                onDragEnd = { commitStroke() },
                                onDragCancel = { commitStroke() }
                            )
                        }
                ) {
                    val width = 5.dp.toPx()
                    strokes.forEach { drawStroke(it.points, it.color, width) }
                    drawStroke(current, selected.color, width)
                }
            }

            Text(
                text = "Выберите линию и проведите пальцем по ней на снимке.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        if (strokes.isNotEmpty()) {
                            strokes.removeAt(strokes.lastIndex)
                            saved = false
                        }
                    },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Отменить штрих") }
                OutlinedButton(
                    onClick = {
                        strokes.clear()
                        saved = false
                    },
                    enabled = strokes.isNotEmpty(),
                    modifier = Modifier.weight(1f)
                ) { Text("Очистить") }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        val now = System.currentTimeMillis()
                        val rendered = renderAnnotated(photo, strokes.toList())
                        val path = saveReadingImage(context, rendered, now)
                        rendered.recycle()
                        val marked = strokes.map { it.featureId }.distinct().mapNotNull { PalmData.byId(it) }
                        HistoryStore.add(
                            context,
                            HistoryEntry(
                                id = now,
                                kind = "photo",
                                title = "Фото · ${formatDate(now)}",
                                text = marked.joinToString("\n\n") { "${it.title}: ${it.meaning}" },
                                imagePath = path
                            )
                        )
                        saved = true
                    },
                    enabled = strokes.isNotEmpty() && !saved,
                    modifier = Modifier.weight(1f)
                ) { Text(if (saved) "Сохранено ✓" else "Сохранить") }
                OutlinedButton(
                    onClick = {
                        bitmap = null
                        strokes.clear()
                        current = emptyList()
                        saved = false
                    },
                    modifier = Modifier.weight(1f)
                ) { Text("Другое фото") }
            }
        }

        message?.let {
            Text(text = it, color = MaterialTheme.colorScheme.secondary)
        }
    }
}

private fun DrawScope.drawStroke(points: List<Offset>, color: Color, width: Float) {
    if (points.size < 2) return
    val path = Path()
    points.forEachIndexed { i, p ->
        val x = p.x * size.width
        val y = p.y * size.height
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = width, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
