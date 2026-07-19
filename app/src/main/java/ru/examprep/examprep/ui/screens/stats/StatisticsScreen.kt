package ru.examprep.examprep.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import ru.examprep.examprep.ui.components.ProgressBarRow
import ru.examprep.examprep.ui.theme.OrangeGradient

@Composable
fun StatisticsScreen(viewModel: StatisticsViewModel, onBack: () -> Unit) {
    val stats by viewModel.stats.collectAsState()

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Spacer(Modifier.width(8.dp))
            Text("Статистика", style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(Icons.Filled.GpsFixed, stats.solvedTasksTotal.toString(), "Решено задач", Modifier.weight(1f))
            StatCard(Icons.Filled.AccessTime, formatDuration(stats.studyTimeMinutes), "Время обучения", Modifier.weight(1f))
            StatCard(Icons.Filled.TrendingUp, "${stats.averageScorePercent}%", "Средний балл", Modifier.weight(1f))
        }

        Spacer(Modifier.height(20.dp))
        Text("Активность за неделю", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        WeeklyActivityChart(stats.weeklyActivity)

        Spacer(Modifier.height(24.dp))
        Text("По предметам", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        stats.subjectAccuracy.forEach { (name, percent) ->
            ProgressBarRow(label = name, percent = percent)
        }
    }
}

@Composable
private fun StatCard(icon: ImageVector, value: String, label: String, modifier: Modifier = Modifier) {
    androidx.compose.foundation.layout.Box(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(OrangeGradient)
            .padding(vertical = 16.dp, horizontal = 8.dp)
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(icon, contentDescription = null, tint = androidx.compose.ui.graphics.Color.White)
            Spacer(Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.titleLarge, color = androidx.compose.ui.graphics.Color.White)
            Text(label, style = MaterialTheme.typography.labelMedium, color = androidx.compose.ui.graphics.Color.White.copy(alpha = 0.9f))
        }
    }
}

@Composable
private fun WeeklyActivityChart(activity: Map<String, Int>) {
    val maxValue = (activity.values.maxOrNull() ?: 1).coerceAtLeast(1)
    Row(
        Modifier.fillMaxWidth().height(140.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        activity.forEach { (day, count) ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(count.toString(), style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
                val heightFraction = count / maxValue.toFloat()
                androidx.compose.foundation.layout.Box(
                    Modifier
                        .width(20.dp)
                        .height((90 * heightFraction.coerceIn(0.05f, 1f)).dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(OrangeGradient)
                )
                Spacer(Modifier.height(6.dp))
                Text(day, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

private fun formatDuration(totalMinutes: Int): String {
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return if (hours > 0) "${hours}ч ${minutes}м" else "${minutes}м"
}
