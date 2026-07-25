package ru.examprep.examprep.ui.screens.testrun

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import ru.examprep.examprep.ui.theme.ErrorRed
import ru.examprep.examprep.ui.theme.SuccessGreen

@Composable
fun TestRunScreen(
    viewModel: TestRunViewModel,
    onFinished: (correctCount: Int, total: Int) -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    if (state.isFinished) {
        LaunchedEffectFinish(state.correctCount, state.questions.size, onFinished)
        return
    }

    val question = state.currentQuestion
    if (question == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButtonBack(onBack)
            Spacer(Modifier.width(8.dp))
            Text(
                "Вопрос ${state.currentIndex + 1} из ${state.questions.size}",
                style = MaterialTheme.typography.titleMedium
            )
        }
        Spacer(Modifier.height(8.dp))
        LinearProgressIndicator(
            progress = { state.progressFraction },
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
        )
        Spacer(Modifier.height(20.dp))

        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Text(question.text, style = MaterialTheme.typography.bodyLarge)

            if (!question.imageUrl.isNullOrBlank()) {
                Spacer(Modifier.height(12.dp))
                coil.compose.AsyncImage(
                    model = question.imageUrl,
                    contentDescription = "Иллюстрация к заданию",
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 260.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = androidx.compose.ui.layout.ContentScale.Fit
                )
            }

            if (!state.isChecked) {
                Spacer(Modifier.height(16.dp))
                NoteSection(noteText = state.noteText, onNoteChange = viewModel::updateNote)
                Spacer(Modifier.height(16.dp))
            }

            if (question.options.isNotEmpty()) {
                question.options.forEach { option ->
                    val isSelected = state.selectedAnswer == option.id
                    val showResult = state.isChecked
                    val bg = when {
                        showResult && option.isCorrect -> SuccessGreen.copy(alpha = 0.15f)
                        showResult && isSelected && !option.isCorrect -> ErrorRed.copy(alpha = 0.15f)
                        isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)
                        else -> MaterialTheme.colorScheme.surface
                    }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp)
                            .clickable(enabled = !state.isChecked) { viewModel.selectAnswer(option.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = bg
                    ) {
                        Row(
                            Modifier.padding(16.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(option.text, style = MaterialTheme.typography.bodyLarge)
                            if (showResult && option.isCorrect) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = SuccessGreen)
                            } else if (showResult && isSelected && !option.isCorrect) {
                                Icon(Icons.Filled.Cancel, contentDescription = null, tint = ErrorRed)
                            }
                        }
                    }
                }
            } else {
                var text by remember(question.id) { mutableStateOf(state.selectedAnswer ?: "") }
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        viewModel.setShortAnswer(it)
                    },
                    label = { Text("Ваш ответ") },
                    enabled = !state.isChecked,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (state.isChecked) {
                Spacer(Modifier.height(16.dp))
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (state.isCorrect) SuccessGreen.copy(alpha = 0.12f) else ErrorRed.copy(alpha = 0.12f)
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(
                            if (state.isCorrect) "Верно!" else "Неверно",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (state.isCorrect) SuccessGreen else ErrorRed
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("Объяснение:", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(question.explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { if (state.isChecked) viewModel.nextQuestion() else viewModel.checkAnswer() },
            enabled = state.selectedAnswer != null || state.isChecked,
            modifier = Modifier.fillMaxWidth().height(52.dp)
        ) {
            Text(if (state.isChecked) "Далее" else "Проверить")
        }
    }
}

/** Черновик пользователя к текущему заданию, свёрнут по умолчанию, чтобы не загромождать экран. */
@Composable
private fun NoteSection(noteText: String, onNoteChange: (String) -> Unit) {
    var expanded by remember { mutableStateOf(noteText.isNotBlank()) }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.EditNote, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(8.dp))
                Text("Черновик", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
                Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
            }
            if (expanded) {
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = noteText,
                    onValueChange = onNoteChange,
                    placeholder = { Text("Место для вычислений и заметок к этому заданию") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 100.dp)
                )
            }
        }
    }
}

@Composable
private fun LaunchedEffectFinish(correct: Int, total: Int, onFinished: (Int, Int) -> Unit) {
    androidx.compose.runtime.LaunchedEffect(Unit) { onFinished(correct, total) }
}

@Composable
private fun IconButtonBack(onBack: () -> Unit) {
    IconButton(onClick = onBack) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
    }
}
