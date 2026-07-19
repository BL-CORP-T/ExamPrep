package ru.examprep.examprep.ui.screens.testresult

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.examprep.examprep.ui.theme.ErrorRed
import ru.examprep.examprep.ui.theme.OrangeGradient
import ru.examprep.examprep.ui.theme.SuccessGreen

@Composable
fun TestResultScreen(
    viewModel: TestResultViewModel,
    onDone: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    if (state.isLoading) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(OrangeGradient, RoundedCornerShape(24.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Тест завершён", style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(
                    "${state.scorePercent}%",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(Modifier.height(4.dp))
                val correctCount = state.reviews.count { it.isCorrect }
                Text(
                    "Верно: $correctCount из ${state.reviews.size}",
                    color = Color.White.copy(alpha = 0.9f)
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        Text("Разбор заданий", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            itemsIndexed(state.reviews) { index, review ->
                ReviewRow(index + 1, review)
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(onClick = onDone, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Готово")
        }
    }
}

@Composable
private fun ReviewRow(number: Int, review: QuestionReview) {
    var expanded by remember { mutableStateOf(false) }
    val color = if (review.isCorrect) SuccessGreen else ErrorRed

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.fillMaxWidth().clickable { expanded = !expanded }
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (review.isCorrect) Icons.Filled.CheckCircle else Icons.Filled.Cancel,
                    contentDescription = null,
                    tint = color
                )
                Spacer(Modifier.width(10.dp))
                Text("Задание $number", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
            }
            if (expanded) {
                Spacer(Modifier.height(10.dp))
                Text(review.question.text, style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Ваш ответ: ${review.givenAnswer ?: "—"}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = color
                )
                Spacer(Modifier.height(4.dp))
                Text("Объяснение:", style = MaterialTheme.typography.labelMedium)
                Text(review.question.explanation, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
