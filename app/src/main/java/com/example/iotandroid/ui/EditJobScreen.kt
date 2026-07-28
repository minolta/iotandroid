package com.example.iotandroid.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.iotandroid.data.Device
import com.example.iotandroid.data.JobPort
import com.example.iotandroid.data.JobPump
import com.example.iotandroid.data.JobSensor
import com.example.iotandroid.data.JobType

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditJobScreen(
    viewModel: JobViewModel,
    deviceViewModel: DeviceViewModel,
    onSave: () -> Unit,
    onCancel: () -> Unit
) {
    val job = viewModel.editingJob.value ?: return
    val context = LocalContext.current
    val devices = deviceViewModel.devices.value
    val jobTypes = viewModel.jobTypes.value
    val isLoading = viewModel.isLoading.value
    val error = viewModel.error.value

    var name by remember(job.id) { mutableStateOf(job.name ?: "") }
    var description by remember(job.id) { mutableStateOf(job.description ?: "") }
    var jobTypeId by remember(job.id) { mutableStateOf(job.jobtype_id ?: job.jobtype?.id) }
    var enable by remember(job.id) { mutableStateOf(job.enable ?: true) }
    var enableLogs by remember(job.id) { mutableStateOf(job.enable_logs ?: false) }
    var runtime by remember(job.id) { mutableStateOf(job.runtime?.toString() ?: "") }
    var waittime by remember(job.id) { mutableStateOf(job.waittime?.toString() ?: "") }
    var stimes by remember(job.id) { mutableStateOf(job.stimes ?: "") }
    var etimes by remember(job.id) { mutableStateOf(job.etimes ?: "") }
    var shumid by remember(job.id) { mutableStateOf(job.shumid ?: "") }
    var ehumid by remember(job.id) { mutableStateOf(job.ehumid ?: "") }

    var ports by remember(job.id) { mutableStateOf(job.ports ?: emptyList()) }
    var pumps by remember(job.id) { mutableStateOf(job.pumps ?: emptyList()) }
    var sensors by remember(job.id) { mutableStateOf(job.sensors ?: emptyList()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(text = "Edit Job", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Name") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        JobTypeDropdown(
            selectedId = jobTypeId,
            selectedName = job.jobtype?.name,
            jobTypes = jobTypes,
            onSelect = { jobTypeId = it },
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

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(checked = enable, onCheckedChange = { enable = it })
            Text("Enabled")
            Spacer(modifier = Modifier.width(16.dp))
            Checkbox(checked = enableLogs, onCheckedChange = { enableLogs = it })
            Text("Enable Logs")
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = runtime,
                onValueChange = { runtime = it },
                label = { Text("Runtime (s)") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = waittime,
                onValueChange = { waittime = it },
                label = { Text("Wait time (s)") },
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = stimes,
                onValueChange = { stimes = it },
                label = { Text("Daily Start Time") },
                modifier = Modifier.weight(1f),
                placeholder = { Text("08:00") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = etimes,
                onValueChange = { etimes = it },
                label = { Text("Daily End Time") },
                modifier = Modifier.weight(1f),
                placeholder = { Text("18:00") }
            )
        }
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = shumid,
                onValueChange = { shumid = it },
                label = { Text("Start Humidity") },
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            OutlinedTextField(
                value = ehumid,
                onValueChange = { ehumid = it },
                label = { Text("End Humidity") },
                modifier = Modifier.weight(1f)
            )
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        HorizontalDivider()
        
        // GPIO Ports Section
        SectionHeader("GPIO Ports", onAdd = {
            ports = ports + JobPort(port = "D1", logic = "High", enable = true)
        })
        ports.forEach { port ->
            JobPortItem(
                port = port,
                devices = devices,
                onUpdate = { updated -> 
                    ports = ports.toMutableList().apply {
                        val i = indexOf(port)
                        if (i != -1) set(i, updated)
                    }
                },
                onRemove = { ports = ports.filter { it !== port } }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()

        // Pumps Section
        SectionHeader("Pumps", onAdd = {
            pumps = pumps + JobPump(port = "d5", logic = "High", runtime = 60, enable = true)
        })
        pumps.forEach { pump ->
            JobPumpItem(
                pump = pump,
                devices = devices,
                onUpdate = { updated -> 
                    pumps = pumps.toMutableList().apply {
                        val i = indexOf(pump)
                        if (i != -1) set(i, updated)
                    }
                },
                onRemove = { pumps = pumps.filter { it !== pump } }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()

        // Sensors Section
        SectionHeader("Sensors", onAdd = {
            sensors = sensors + JobSensor(name = "New Sensor", sensorType = "humidity", readPath = "/", enable = true)
        })
        sensors.forEach { sensor ->
            JobSensorItem(
                sensor = sensor,
                devices = devices,
                onUpdate = { updated -> 
                    sensors = sensors.toMutableList().apply {
                        val i = indexOf(sensor)
                        if (i != -1) set(i, updated)
                    }
                },
                onRemove = { sensors = sensors.filter { it !== sensor } }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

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
                    val updatedJob = job.copy(
                        name = name,
                        description = description,
                        jobtype_id = jobTypeId,
                        enable = enable,
                        enable_logs = enableLogs,
                        runtime = runtime.toLongOrNull(),
                        waittime = waittime.toLongOrNull(),
                        stimes = stimes.ifBlank { null },
                        etimes = etimes.ifBlank { null },
                        shumid = shumid.ifBlank { null },
                        ehumid = ehumid.ifBlank { null },
                        ports = ports,
                        pumps = pumps,
                        sensors = sensors
                    )
                    viewModel.saveJob(context, updatedJob, onSave)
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
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun SectionHeader(title: String, onAdd: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium)
        IconButton(onClick = onAdd) {
            Icon(Icons.Default.Add, contentDescription = "Add $title")
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobPortItem(port: JobPort, devices: List<Device>, onUpdate: (JobPort) -> Unit, onRemove: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DeviceDropdown(selectedId = port.device_id ?: port.device?.id, devices = devices, onSelect = { onUpdate(port.copy(device_id = it)) }, modifier = Modifier.weight(1f))
                IconButton(onClick = onRemove) { Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error) }
            }
            Row {
                OutlinedTextField(value = port.port ?: "", onValueChange = { onUpdate(port.copy(port = it)) }, label = { Text("Port") }, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(value = port.logic ?: "High", onValueChange = { onUpdate(port.copy(logic = it)) }, label = { Text("Logic") }, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row {
                OutlinedTextField(value = port.runtime?.toString() ?: "", onValueChange = { onUpdate(port.copy(runtime = it.toLongOrNull())) }, label = { Text("Runtime (s)") }, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(value = port.waittime?.toString() ?: "", onValueChange = { onUpdate(port.copy(waittime = it.toLongOrNull())) }, label = { Text("Wait (s)") }, modifier = Modifier.weight(1f))
            }
        }
    }
}

@Composable
fun JobPumpItem(pump: JobPump, devices: List<Device>, onUpdate: (JobPump) -> Unit, onRemove: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DeviceDropdown(selectedId = pump.device_id ?: pump.device?.id, devices = devices, onSelect = { onUpdate(pump.copy(device_id = it)) }, modifier = Modifier.weight(1f))
                IconButton(onClick = onRemove) { Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error) }
            }
            Row {
                OutlinedTextField(value = pump.port ?: "", onValueChange = { onUpdate(pump.copy(port = it)) }, label = { Text("Port") }, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(value = pump.logic ?: "High", onValueChange = { onUpdate(pump.copy(logic = it)) }, label = { Text("Logic") }, modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = pump.runtime?.toString() ?: "", onValueChange = { onUpdate(pump.copy(runtime = it.toLongOrNull())) }, label = { Text("Runtime (s)") }, modifier = Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun JobSensorItem(sensor: JobSensor, devices: List<Device>, onUpdate: (JobSensor) -> Unit, onRemove: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                DeviceDropdown(selectedId = sensor.device_id ?: sensor.device?.id, devices = devices, onSelect = { onUpdate(sensor.copy(device_id = it)) }, modifier = Modifier.weight(1f))
                IconButton(onClick = onRemove) { Icon(Icons.Default.Delete, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error) }
            }
            OutlinedTextField(value = sensor.name ?: "", onValueChange = { onUpdate(sensor.copy(name = it)) }, label = { Text("Sensor Name") }, modifier = Modifier.fillMaxWidth())
            Row {
                OutlinedTextField(value = sensor.sensorType ?: "", onValueChange = { onUpdate(sensor.copy(sensorType = it)) }, label = { Text("Type") }, modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.width(8.dp))
                OutlinedTextField(value = sensor.readPath ?: "", onValueChange = { onUpdate(sensor.copy(readPath = it)) }, label = { Text("Path") }, modifier = Modifier.weight(1f))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JobTypeDropdown(
    selectedId: Long?,
    selectedName: String?,
    jobTypes: List<JobType>,
    onSelect: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedType = jobTypes.find { it.id == selectedId }
    
    val displayText = selectedType?.name ?: selectedName ?: "Select Job Type"
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = displayText,
            onValueChange = {},
            readOnly = true,
            label = { Text("Job Type") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            jobTypes.forEach { type ->
                DropdownMenuItem(
                    text = { Text(type.name ?: "Type #${type.id}") },
                    onClick = {
                        onSelect(type.id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceDropdown(selectedId: Long?, devices: List<Device>, onSelect: (Long) -> Unit, modifier: Modifier = Modifier) {
    var expanded by remember { mutableStateOf(false) }
    val selectedDevice = devices.find { it.id == selectedId }
    
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selectedDevice?.name ?: selectedDevice?.ip ?: "Select Device",
            onValueChange = {},
            readOnly = true,
            label = { Text("Device") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable).fillMaxWidth()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            devices.forEach { device ->
                DropdownMenuItem(
                    text = { Text(device.name ?: device.ip ?: "Device #${device.id}") },
                    onClick = {
                        onSelect(device.id)
                        expanded = false
                    }
                )
            }
        }
    }
}
