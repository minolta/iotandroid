package com.example.iotandroid.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iotandroid.data.RunningTask

@Composable
fun RunningTasksScreen(
    viewModel: TaskViewModel,
    onTaskClick: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val response = viewModel.response.value
    val error = viewModel.error.value

    DisposableEffect(Unit) {
        viewModel.startPolling(context)
        onDispose {
            viewModel.stopPolling()
        }
    }

    Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
        if (response != null) {
            StatsHeader(response.activeCount, response.tasks.size)
            Spacer(modifier = Modifier.height(16.dp))
            
            response.heapMemory?.let { heap ->
                MemoryUsageBar(used = heap.usedBytes, max = heap.maxBytes)
                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        if (error != null) {
            Text(text = error, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(response?.tasks ?: emptyList(), key = { it.jobId }) { task ->
                TaskItem(
                    task = task,
                    onKill = { viewModel.killTask(context, task.jobId) },
                    onClick = { onTaskClick(task.jobId) }
                )
            }
        }
    }
}

@Composable
fun StatsHeader(activeCount: Int, shownCount: Int) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Column {
            Text(text = "Active now", style = MaterialTheme.typography.labelMedium)
            Text(text = activeCount.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        Column(horizontalAlignment = Alignment.End) {
            Text(text = "Shown", style = MaterialTheme.typography.labelMedium)
            Text(text = shownCount.toString(), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun MemoryUsageBar(used: Long, max: Long) {
    val percent = if (max > 0) (used.toDouble() / max.toDouble()).coerceIn(0.0, 1.0) else 0.0
    Column {
        Text(text = "Heap Memory Usage", style = MaterialTheme.typography.labelMedium)
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = percent.toFloat(),
            modifier = Modifier.fillMaxWidth().height(8.dp),
            color = if (percent > 0.8) Color.Red else MaterialTheme.colorScheme.primary
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = formatBytes(used), style = MaterialTheme.typography.bodySmall)
            Text(text = "${(percent * 100).toInt()}%", style = MaterialTheme.typography.bodySmall)
            Text(text = formatBytes(max), style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun TaskItem(task: RunningTask, onKill: () -> Unit, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = task.jobName ?: "#${task.jobId}", style = MaterialTheme.typography.titleMedium)
                Text(text = task.deviceName ?: "Device #${task.deviceId}", style = MaterialTheme.typography.bodyMedium)
                Text(text = "Status: ${if (task.running) "Running" else "Finished"}", style = MaterialTheme.typography.bodySmall)
                Text(text = "State: ${task.state ?: "—"}", style = MaterialTheme.typography.bodySmall)
            }
            if (task.running) {
                Button(onClick = onKill, colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                    Text("Kill")
                }
            }
        }
    }
}

private fun formatBytes(bytes: Long): String {
    val kb = bytes / 1024
    val mb = kb / 1024
    return if (mb > 0) "$mb MB" else "$kb KB"
}
