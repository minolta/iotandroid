package com.example.iotandroid.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.iotandroid.data.Job
import kotlinx.coroutines.delay

@Composable
fun JobListScreen(
    viewModel: JobViewModel,
    onJobClick: (Job) -> Unit,
    modifier: Modifier = Modifier
) {
    val jobs = viewModel.jobs.value
    val isLoading = viewModel.isLoading.value
    val error = viewModel.error.value
    val message = viewModel.message.value
    val searchQuery = viewModel.searchQuery.value
    val context = LocalContext.current

    LaunchedEffect(message) {
        if (message != null) {
            delay(3000)
            viewModel.clearMessage()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { 
                    viewModel.setSearchQuery(it)
                    viewModel.searchJobs(context, it)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                placeholder = { Text("Search jobs...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true
            )

            if (message != null) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = message,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            if (isLoading && jobs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (error != null && jobs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Error: $error",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(jobs, key = { it.id }) { job ->
                        JobItem(
                            job = job,
                            onClick = { onJobClick(job) },
                            onRunClick = { viewModel.directRun(context, job.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun JobItem(job: Job, onClick: () -> Unit, onRunClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = job.name ?: "Unnamed Job", style = MaterialTheme.typography.titleMedium)
                    Text(text = "Type: ${job.jobtype?.name ?: "N/A"}", style = MaterialTheme.typography.bodyMedium)
                }
                
                Button(
                    onClick = onRunClick,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Run", style = MaterialTheme.typography.labelMedium)
                }
            }
            
            Text(text = "Device: ${job.device?.name ?: job.device?.ip ?: "N/A"}", style = MaterialTheme.typography.bodySmall)
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (job.enable == true) "Enabled" else "Disabled",
                    color = if (job.enable == true) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge
                )
                if (job.stimes != null && job.etimes != null) {
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(text = "${job.stimes} - ${job.etimes}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
