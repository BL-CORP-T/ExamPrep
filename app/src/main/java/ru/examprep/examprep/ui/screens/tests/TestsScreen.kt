package ru.examprep.examprep.ui.screens.tests

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import ru.examprep.examprep.domain.model.ExamVariant
import ru.examprep.examprep.ui.theme.OrangeGradient
import ru.examprep.examprep.ui.theme.OrangeStart

@Composable
fun TestsScreen(
    viewModel: TestsViewModel,
    onVariantReady: (ExamVariant) -> Unit,
    onOpenQuickTest: () -> Unit,
    onOpenTopicPicker: () -> Unit
) {
    val state by viewModel.generateState.collectAsState()
    val completedCount by viewModel.completedCount.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val selectedSubjectId by viewModel.selectedSubjectId.collectAsState()

    LaunchedEffect(state) {
        if (state is GenerateState.Done) {
            onVariantReady((state as GenerateState.Done).variant)
            viewModel.resetState()
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Тесты", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        Text("Предмет", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            subjects.forEach { subject ->
                SubjectChip(
                    name = subject.name,
                    selected = subject.id == selectedSubjectId,
                    onClick = { viewModel.selectSubject(subject.id) }
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        val isGenerating = state is GenerateState.Generating

        TestCard(
            title = if (isGenerating) "Генерируем..." else "Сгенерировать вариант",
            subtitle = null,
            gradient = OrangeGradient,
            onClick = { if (!isGenerating) viewModel.generateFullVariant() }
        )
        Spacer(Modifier.height(16.dp))
        TestCard(
            title = "Быстрый тест",
            subtitle = "Вопросов: 10",
            gradient = OrangeGradient,
            onClick = onOpenQuickTest
        )
        Spacer(Modifier.height(16.dp))
        TestCard(
            title = "Тематика",
            subtitle = "Выбрать тему →",
            gradient = OrangeGradient,
            onClick = onOpenTopicPicker
        )
        Spacer(Modifier.height(16.dp))
        TestCard(
            title = "Сделано",
            subtitle = "$completedCount тестов",
            gradient = null,
            onClick = {}
        )

        if (state is GenerateState.Error) {
            Spacer(Modifier.height(12.dp))
            Text(
                (state as GenerateState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
private fun SubjectChip(name: String, selected: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) OrangeGradient else SolidColor(MaterialTheme.colorScheme.surfaceVariant))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Text(
            name,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@Composable
private fun TestCard(
    title: String,
    subtitle: String?,
    gradient: androidx.compose.ui.graphics.Brush?,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(gradient ?: SolidColor(OrangeStart))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.9f))
            }
        }
    }
}
