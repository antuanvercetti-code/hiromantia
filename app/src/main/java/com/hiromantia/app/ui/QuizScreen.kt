package com.hiromantia.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.hiromantia.app.data.HistoryEntry
import com.hiromantia.app.data.HistoryStore
import com.hiromantia.app.data.QuizData
import com.hiromantia.app.data.ReadingSection
import com.hiromantia.app.data.formatDate

@Composable
fun QuizScreen() {
    val questions = QuizData.questions
    var index by rememberSaveable { mutableStateOf(0) }
    var answers by rememberSaveable { mutableStateOf(IntArray(questions.size) { -1 }) }
    var finished by rememberSaveable { mutableStateOf(false) }
    var saved by rememberSaveable { mutableStateOf(false) }

    if (finished) {
        ResultView(
            answers = answers,
            saved = saved,
            onSaved = { saved = true },
            onRestart = {
                index = 0
                answers = IntArray(questions.size) { -1 }
                finished = false
                saved = false
            }
        )
    } else {
        val question = questions[index]
        val last = questions.size - 1

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            Text(
                text = "Вопрос ${index + 1} из ${questions.size}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            LinearProgressIndicator(
                progress = { (index + 1f) / questions.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = question.topic,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = question.text,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
                Text(
                    text = question.hint,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
                )
                question.options.forEachIndexed { i, option ->
                    OptionCard(
                        label = option.label,
                        selected = answers[index] == i,
                        onClick = {
                            val copy = answers.copyOf()
                            copy[index] = i
                            answers = copy
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = { if (index > 0) index -= 1 },
                    enabled = index > 0,
                    modifier = Modifier.weight(1f)
                ) { Text("Назад") }
                Button(
                    onClick = { if (index < last) index += 1 else finished = true },
                    enabled = answers[index] >= 0,
                    modifier = Modifier.weight(1f)
                ) { Text(if (index < last) "Далее" else "Показать разбор") }
            }
        }
    }
}

@Composable
private fun OptionCard(label: String, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surface
            }
        ),
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun ResultView(
    answers: IntArray,
    saved: Boolean,
    onSaved: () -> Unit,
    onRestart: () -> Unit
) {
    val context = LocalContext.current
    val sections: List<ReadingSection> = QuizData.buildReading(answers)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Ваш разбор",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary
        )

        sections.forEach { section ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(
                        text = section.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                    Text(
                        text = section.text,
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        DisclaimerNote()

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Button(
                onClick = {
                    val now = System.currentTimeMillis()
                    HistoryStore.add(
                        context,
                        HistoryEntry(
                            id = now,
                            kind = "quiz",
                            title = "Опросник · ${formatDate(now)}",
                            text = sections.joinToString("\n\n") { "${it.title}: ${it.text}" },
                            imagePath = null
                        )
                    )
                    onSaved()
                },
                enabled = !saved,
                modifier = Modifier.weight(1f)
            ) { Text(if (saved) "Сохранено ✓" else "Сохранить") }
            OutlinedButton(
                onClick = onRestart,
                modifier = Modifier.weight(1f)
            ) { Text("Заново") }
        }
    }
}
