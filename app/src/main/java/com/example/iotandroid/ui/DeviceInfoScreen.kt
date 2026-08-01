package com.example.iotandroid.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.iotandroid.data.Device
import com.example.iotandroid.data.DeviceInfoGroup
import com.example.iotandroid.data.IoCommand
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DeviceInfoScreen(
    viewModel: DeviceInfoViewModel,
    onDeviceClick: (Device) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val devices = viewModel.devices.value
    val dashboardState = viewModel.dashboardState.value
    val groups = dashboardState.groups
    val activeGroupId = dashboardState.activeGroupId
    val liveStates = viewModel.liveStates
    val isLoading = viewModel.isLoading.value
    val error = viewModel.error.value
    val message = viewModel.message.value

    val activeGroup = remember(activeGroupId, groups) { 
        groups.find { it.id == activeGroupId } 
    }
    val selectedIds = remember(activeGroup) { 
        activeGroup?.deviceIds?.toSet() ?: emptySet() 
    }

    val selectedIndex = groups.indexOfFirst { it.id == activeGroupId }.coerceAtLeast(0)

    var showManagement by remember { mutableStateOf(false) }
    var showBatchIo by remember { mutableStateOf(false) }

    DisposableEffect(Unit) {
        viewModel.startPolling(context)
        onDispose { viewModel.stopPolling() }
    }

    LaunchedEffect(message) {
        if (message != null) {
            delay(3000)
            viewModel.clearMessage()
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column {
            // Group Tabs & Management Toggle
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (groups.isNotEmpty()) {
                    val safeIndex = selectedIndex.coerceIn(0, groups.size - 1)
                    ScrollableTabRow(
                        selectedTabIndex = safeIndex,
                        modifier = Modifier.weight(1f),
                        edgePadding = 16.dp,
                        divider = {}
                    ) {
                        groups.forEach { group ->
                            val hasError = viewModel.hasGroupError(group)
                            Tab(
                                selected = activeGroupId == group.id,
                                onClick = { viewModel.selectGroup(group.id) },
                                text = {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text("${group.name} (${group.deviceIds.size})")
                                        if (hasError) {
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                Icons.Default.Error,
                                                contentDescription = "Error in group",
                                                modifier = Modifier.size(14.dp),
                                                tint = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
                IconButton(onClick = { showBatchIo = true }) {
                    Icon(
                        Icons.Default.Add, // Using Add as a placeholder for Batch IO
                        contentDescription = "Batch IO",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { showManagement = !showManagement }) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = "Manage Groups",
                        tint = if (showManagement) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (showManagement && activeGroup != null) {
                GroupManagementPanel(
                    group = activeGroup,
                    allDevices = devices,
                    onCreateGroup = { viewModel.createGroup(it) },
                    onDeleteGroup = { viewModel.deleteGroup(it) },
                    onToggleDevice = { viewModel.toggleDeviceSelection(it) },
                    onUpdateFields = { viewModel.updateActiveGroupFields(it) }
                )
                HorizontalDivider()
            } else if (activeGroup != null) {
                // Quick Add Bar (only shown when not in management mode)
                QuickAddDeviceBar(
                    allDevices = devices,
                    selectedIds = selectedIds,
                    onAdd = { viewModel.toggleDeviceSelection(it) }
                )
            }

            if (message != null) {
                Surface(color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(text = message, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (error != null) {
                Surface(color = MaterialTheme.colorScheme.errorContainer, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Background Refresh Error: $error",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            if (isLoading && devices.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (error != null && devices.isEmpty()) {
                // Already shown banner above, but if empty show main error message too
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "Failed to load device list.", color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
                }
            } else {
                val displayedDevices = devices.filter { selectedIds.contains(it.id) }
                if (displayedDevices.isEmpty() && !showManagement) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "No devices in this group. Select a device above to monitor it.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }
                } else {
                    LazyColumn(contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxSize()) {
                        items(displayedDevices, key = { it.id }) { device ->
                            LiveDeviceItem(
                                device = device,
                                state = liveStates[device.id] ?: DeviceLiveState(),
                                columnKeys = activeGroup?.columnKeys ?: emptyList(),
                                onRestart = { viewModel.restartDevice(context, device.id) },
                                onRemove = { viewModel.toggleDeviceSelection(device.id) },
                                onEdit = { onDeviceClick(device) }
                            )
                        }
                    }
                }
            }
        }

        if (showBatchIo && activeGroup != null) {
            BatchIoDialog(
                devices = devices.filter { activeGroup.deviceIds.contains(it.id) },
                initialConfigs = viewModel.batchIoConfig.value,
                onDismiss = { showBatchIo = false },
                onRun = { commands ->
                    viewModel.batchDirectIo(context, commands)
                    showBatchIo = false
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BatchIoDialog(
    devices: List<Device>,
    initialConfigs: Map<Long, IoCommand>,
    onDismiss: () -> Unit,
    onRun: (List<IoCommand>) -> Unit
) {
    // State to hold per-device config
    var deviceConfigs by remember(devices) { 
        mutableStateOf(
            devices.associate { device -> 
                val existing = initialConfigs[device.id]
                device.id to (existing ?: IoCommand(device.id, "D1", 1, 1000L))
            }
        ) 
    }
    var selectedDeviceIds by remember { mutableStateOf(emptySet<Long>()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Batch Direct IO (Per Device)") },
        text = {
            Column(modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp).verticalScroll(rememberScrollState())) {
                devices.forEach { device ->
                    val isSelected = selectedDeviceIds.contains(device.id)
                    val config = deviceConfigs[device.id]!!

                    Card(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = isSelected,
                                    onCheckedChange = { checked ->
                                        selectedDeviceIds = if (checked) selectedDeviceIds + device.id else selectedDeviceIds - device.id
                                    }
                                )
                                Text(device.name ?: device.ip ?: "#${device.id}", fontWeight = FontWeight.Bold)
                            }
                            
                            if (isSelected) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = config.port,
                                        onValueChange = { deviceConfigs = deviceConfigs + (device.id to config.copy(port = it)) },
                                        label = { Text("Port") },
                                        modifier = Modifier.weight(1f),
                                        textStyle = MaterialTheme.typography.bodySmall
                                    )
                                    OutlinedTextField(
                                        value = config.value.toString(),
                                        onValueChange = { 
                                            val newVal = it.toIntOrNull() ?: 0
                                            deviceConfigs = deviceConfigs + (device.id to config.copy(value = newVal)) 
                                        },
                                        label = { Text("Value") },
                                        modifier = Modifier.weight(0.8f),
                                        textStyle = MaterialTheme.typography.bodySmall
                                    )
                                    OutlinedTextField(
                                        value = config.delayMs.toString(),
                                        onValueChange = { 
                                            val newDelay = it.toLongOrNull() ?: 0L
                                            deviceConfigs = deviceConfigs + (device.id to config.copy(delayMs = newDelay)) 
                                        },
                                        label = { Text("Delay (ms)") },
                                        modifier = Modifier.weight(1.2f),
                                        textStyle = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val commands = selectedDeviceIds.map { deviceConfigs[it]!! }
                    onRun(commands)
                },
                enabled = selectedDeviceIds.isNotEmpty()
            ) {
                Text("Run Batch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickAddDeviceBar(
    allDevices: List<Device>,
    selectedIds: Set<Long>,
    onAdd: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val availableDevices = remember(allDevices, selectedIds, searchQuery) {
        allDevices.filter { 
            !selectedIds.contains(it.id) && 
            (it.name?.contains(searchQuery, ignoreCase = true) == true || 
             it.ip?.contains(searchQuery, ignoreCase = true) == true ||
             it.id.toString().contains(searchQuery))
        }
    }
    var selectedId by remember { mutableStateOf<Long?>(null) }
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = !expanded },
            modifier = Modifier.weight(1f)
        ) {
            val selectedDevice = allDevices.find { it.id == selectedId }
            OutlinedTextField(
                value = if (expanded) searchQuery else (selectedDevice?.let { "${it.name ?: it.ip} (#${it.id})" } ?: ""),
                onValueChange = { searchQuery = it },
                label = { Text("Quick Add Device...") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable).fillMaxWidth(),
                textStyle = MaterialTheme.typography.bodySmall
            )
            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                if (availableDevices.isEmpty()) {
                    DropdownMenuItem(
                        text = { Text(if (searchQuery.isEmpty()) "No more devices available" else "No matching devices") },
                        onClick = { expanded = false },
                        enabled = false
                    )
                } else {
                    availableDevices.forEach { device ->
                        DropdownMenuItem(
                            text = { Text("${device.name ?: device.ip} (#${device.id})") },
                            onClick = {
                                selectedId = device.id
                                searchQuery = ""
                                expanded = false
                            }
                        )
                    }
                }
            }
        }
        Button(
            onClick = { selectedId?.let { onAdd(it); selectedId = null } },
            enabled = selectedId != null,
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Text("Add")
        }
    }
}

@Composable
fun GroupManagementPanel(
    group: DeviceInfoGroup,
    allDevices: List<Device>,
    onCreateGroup: (String) -> Unit,
    onDeleteGroup: (String) -> Unit,
    onToggleDevice: (Long) -> Unit,
    onUpdateFields: (List<String>) -> Unit
) {
    var newGroupName by remember { mutableStateOf("") }
    var fieldsText by remember(group.id) { mutableStateOf(group.columnKeys.joinToString(", ")) }
    var deviceSearchQuery by remember { mutableStateOf("") }

    val filteredDevices = remember(allDevices, deviceSearchQuery) {
        allDevices.filter {
            it.name?.contains(deviceSearchQuery, ignoreCase = true) == true ||
            it.ip?.contains(deviceSearchQuery, ignoreCase = true) == true ||
            it.id.toString().contains(deviceSearchQuery)
        }
    }

    Column(modifier = Modifier.fillMaxWidth().heightIn(max = 450.dp)) {
        // Linear Add Group Row
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = newGroupName,
                onValueChange = { newGroupName = it },
                label = { Text("Add New Group") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                placeholder = { Text("e.g. Office, Living Room") }
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = { if (newGroupName.isNotBlank()) { onCreateGroup(newGroupName); newGroupName = "" } },
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Create Group", tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        
        // Edit Fields Section
        OutlinedTextField(
            value = fieldsText,
            onValueChange = { fieldsText = it },
            label = { Text("Display Fields for ${group.name}") },
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            placeholder = { Text("e.g. uptime, v, h, error") },
            trailingIcon = {
                TextButton(onClick = {
                    val keys = fieldsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                    onUpdateFields(keys)
                }) {
                    Text("Apply")
                }
            }
        )
        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
        
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "Devices in ${group.name}:", style = MaterialTheme.typography.labelLarge)
            TextButton(
                onClick = { onDeleteGroup(group.id) },
                colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
            ) {
                Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Delete Group")
            }
        }

        OutlinedTextField(
            value = deviceSearchQuery,
            onValueChange = { deviceSearchQuery = it },
            label = { Text("Search Devices to add/remove") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text("Search by name, IP, or ID") },
            singleLine = true,
            trailingIcon = { if (deviceSearchQuery.isNotEmpty()) IconButton(onClick = { deviceSearchQuery = "" }) { Icon(Icons.Default.Delete, contentDescription = "Clear") } }
        )
        
        LazyColumn(modifier = Modifier.fillMaxWidth().weight(1f).padding(horizontal = 8.dp)) {
            items(filteredDevices, key = { it.id }) { device ->
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { onToggleDevice(device.id) }.padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = group.deviceIds.contains(device.id),
                        onCheckedChange = { onToggleDevice(device.id) }
                    )
                    Text(text = device.name ?: device.ip ?: "Device #${device.id}", style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

@Composable
fun LiveDeviceItem(
    device: Device,
    state: DeviceLiveState,
    columnKeys: List<String>,
    onRestart: () -> Unit,
    onRemove: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Column(
                    modifier = Modifier.weight(1f).clickable { onEdit() }
                ) {
                    Text(text = device.name ?: "Device #${device.id}", style = MaterialTheme.typography.titleMedium)
                    Text(text = device.ip ?: "No IP", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                }
                if (state.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else if (state.error != null) {
                    Text(text = state.error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.labelSmall)
                } else {
                    Text(text = "OK", color = Color(0xFF4CAF50), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            state.data?.let { json ->
                FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    columnKeys.forEach { key ->
                        if (key.lowercase() == "error") {
                            MetricItem(label = "Error", value = state.error ?: "None")
                        } else {
                            MetricItem(label = key.replaceFirstChar { if (it.isLowerCase()) it.titlecase(java.util.Locale.getDefault()) else it.toString() }, value = formatValue(json[key], if (key == "h") "%" else if (key == "t") "°C" else ""))
                        }
                    }
                }
            }

            if (state.data == null && columnKeys.any { it.lowercase() == "error" }) {
                FlowRow(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    MetricItem(label = "Error", value = state.error ?: "Loading...")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                OutlinedButton(
                    onClick = onRemove,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text("Remove", style = MaterialTheme.typography.labelMedium)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = onRestart,
                    enabled = !state.isRestarting && !device.ip.isNullOrBlank(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    if (state.isRestarting) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(text = if (state.isRestarting) "Restarting" else "Restart", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun MetricItem(label: String, value: String) {
    Column {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        Text(text = value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

private fun formatValue(value: Any?, unit: String = ""): String {
    return try {
        when (value) {
            null -> "—"
            is Number -> "${String.format(java.util.Locale.US, "%.1f", value.toDouble())}$unit"
            is String -> {
                val num = value.toDoubleOrNull()
                if (num != null) "${String.format(java.util.Locale.US, "%.1f", num)}$unit" else "$value$unit"
            }
            else -> "$value$unit"
        }
    } catch (_: Exception) {
        "—"
    }
}
