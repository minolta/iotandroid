package com.example.iotandroid.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun EditDeviceScreen(
    viewModel: DeviceViewModel,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val device = viewModel.editingDevice.value ?: return
    val context = LocalContext.current
    val isLoading = viewModel.isLoading.value
    val error = viewModel.error.value

    var name by remember { mutableStateOf(device.name ?: "") }
    var code by remember { mutableStateOf(device.code ?: "") }
    var ip by remember { mutableStateOf(device.ip ?: "") }
    var mac by remember { mutableStateOf(device.mac ?: "") }
    var description by remember { mutableStateOf(device.description ?: "") }
    var version by remember { mutableStateOf(device.version ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "Edit Device", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = code,
            onValueChange = { code = it },
            label = { Text("Code") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = ip,
            onValueChange = { ip = it },
            label = { Text("IP Address") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = mac,
            onValueChange = { mac = it },
            label = { Text("MAC Address") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = version,
            onValueChange = { version = it },
            label = { Text("Version") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (error != null) {
            Text(text = error, color = MaterialTheme.colorScheme.error)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onCancel, enabled = !isLoading) {
                Text("Cancel")
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = {
                    val updatedDevice = device.copy(
                        name = name,
                        code = code,
                        ip = ip,
                        mac = mac,
                        description = description,
                        version = version
                    )
                    viewModel.saveDevice(context, updatedDevice, onSave)
                },
                enabled = !isLoading && name.isNotEmpty()
            ) {
                if (isLoading) {
                    CircularProgressIndicator(size = 20.dp, color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Text("Save")
                }
            }
        }
    }
}
