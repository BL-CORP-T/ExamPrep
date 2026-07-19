package ru.examprep.examprep.ui.screens.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import ru.examprep.examprep.domain.model.Achievement
import ru.examprep.examprep.ui.components.ProgressBarRow
import ru.examprep.examprep.ui.components.SectionCard
import ru.examprep.examprep.ui.theme.OrangeGradient
import ru.examprep.examprep.ui.theme.OrangeStart
import ru.examprep.examprep.ui.theme.PeachCardGradient

@Composable
fun ProgressScreen(viewModel: ProgressViewModel, achievements: List<Achievement>) {
    val progress by viewModel.progress.collectAsState()
    val latestUnlocked = achievements.lastOrNull { it.isUnlocked }

    Column(Modifier.fillMaxSize().padding(horizontal = 20.dp)) {
        Spacer(Modifier.height(24.dp))
        Text("Прогресс", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item {
                SectionCard(background = PeachCardGradient) {
                    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgress(percent = progress.overallPercent)
                    }
                    Spacer(Modifier.height(16.dp))
                    progress.subjectProgress.forEach { (name, percent) ->
                        ProgressBarRow(label = name, percent = percent)
                    }
                }
            }
            item {
                SectionCard(background = OrangeGradient) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Достижения", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("Последнее полученное", color = Color.White.copy(alpha = 0.85f))
                    }
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        color = Color.White.copy(alpha = 0.15f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp)
                    ) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                if (latestUnlocked != null) {
                                    Text(latestUnlocked.title, color = Color.White, style = MaterialTheme.typography.titleMedium)
                                    Text(latestUnlocked.description, color = Color.White.copy(alpha = 0.85f))
                                } else {
                                    Text("Пока нет достижений", color = Color.White, style = MaterialTheme.typography.titleMedium)
                                    Text("Пройдите первый тест, чтобы получить значок", color = Color.White.copy(alpha = 0.85f))
                                }
                            }
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun CircularProgress(percent: Int) {
    Box(Modifier.size(180.dp), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(180.dp)) {
            val stroke = 14.dp.toPx()
            drawArc(
                color = Color(0x33FF7A30),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = stroke),
                size = Size(size.width - stroke, size.height - stroke),
                topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2)
            )
            drawArc(
                color = OrangeStart,
                startAngle = -90f,
                sweepAngle = 360f * (percent / 100f),
                useCenter = false,
                style = Stroke(width = stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                size = Size(size.width - stroke, size.height - stroke),
                topLeft = androidx.compose.ui.geometry.Offset(stroke / 2, stroke / 2)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$percent%", style = MaterialTheme.typography.headlineMedium)
            Text("выполнено", style = MaterialTheme.typography.bodyMedium)
        }
    }
}
