package ru.examprep.examprep.ui.screens.study

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import ru.examprep.examprep.domain.model.Subject
import ru.examprep.examprep.ui.components.SectionCard
import ru.examprep.examprep.ui.theme.OrangeGradient
import ru.examprep.examprep.ui.theme.PeachCardGradient

@Composable
fun StudyScreen(
    viewModel: StudyViewModel,
    onOpenSubject: (Subject) -> Unit,
    onOpenSavedVariants: () -> Unit,
    onOpenProgress: () -> Unit,
    onOpenTheory: () -> Unit
) {
    val subjects by viewModel.subjects.collectAsState()
    val savedCount by viewModel.savedVariantsCount.collectAsState()

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Учёба", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                SectionCard(background = PeachCardGradient) {
                    Text("Предметы", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(12.dp))
                    subjects.forEach { subject ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable { onOpenSubject(subject) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Column(Modifier.padding(16.dp)) {
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(subject.name, style = MaterialTheme.typography.titleMedium)
                                    Text("${subject.topicsCount} тем", color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { subject.progressPercent / 100f },
                                    modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp))
                                )
                            }
                        }
                    }
                }
            }

            item {
                ActionCard(
                    icon = Icons.Filled.Description,
                    title = "Сохранённые варианты",
                    subtitle = "$savedCount вариантов экзамена",
                    gradient = OrangeGradient,
                    onClick = onOpenSavedVariants
                )
            }
            item {
                ActionCard(
                    icon = Icons.Filled.TrendingUp,
                    title = "Прогресс обучения",
                    subtitle = "Смотреть статистику",
                    gradient = OrangeGradient,
                    onClick = onOpenProgress
                )
            }
            item {
                ActionCard(
                    icon = Icons.Filled.MenuBook,
                    title = "Теория",
                    subtitle = "Разбор тем",
                    gradient = OrangeGradient,
                    onClick = onOpenTheory
                )
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun ActionCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    gradient: androidx.compose.ui.graphics.Brush?,
    badge: String? = null,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(gradient ?: androidx.compose.ui.graphics.SolidColor(Color(0xFFBFBFC2)))
            .clickable(onClick = onClick)
            .padding(20.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = Color.White)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.85f))
            }
            if (badge != null) {
                Surface(shape = RoundedCornerShape(12.dp), color = Color.White.copy(alpha = 0.3f)) {
                    Text(badge, color = Color.White, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }
    }
}
