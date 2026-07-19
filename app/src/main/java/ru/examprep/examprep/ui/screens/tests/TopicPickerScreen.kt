package ru.examprep.examprep.ui.screens.tests

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.examprep.examprep.domain.model.ExamVariant

@Composable
fun TopicPickerScreen(
    pickerViewModel: TopicPickerViewModel,
    testsViewModel: TestsViewModel,
    onVariantReady: (ExamVariant) -> Unit,
    onBack: () -> Unit
) {
    val groups by pickerViewModel.groups.collectAsState()
    val generateState by testsViewModel.generateState.collectAsState()

    LaunchedEffect(generateState) {
        if (generateState is GenerateState.Done) {
            onVariantReady((generateState as GenerateState.Done).variant)
            testsViewModel.resetState()
        }
    }

    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
            }
            Spacer(Modifier.width(8.dp))
            Text("Тематика", style = MaterialTheme.typography.headlineMedium)
        }
        Spacer(Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            groups.forEach { group ->
                item {
                    Text(group.subject.name, style = MaterialTheme.typography.titleMedium)
                }
                items(group.topics, key = { it.id }) { topic ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { testsViewModel.generateTopicVariant(topic.id) },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            "№${topic.taskNumberInExam}. ${topic.name}",
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }
        }
    }
}
