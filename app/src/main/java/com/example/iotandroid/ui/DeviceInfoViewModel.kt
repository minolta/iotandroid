package com.example.iotandroid.ui

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iotandroid.data.Device
import com.example.iotandroid.data.DeviceInfoGroup
import com.example.iotandroid.data.IoCommand
import com.example.iotandroid.data.SettingsManager
import com.example.iotandroid.network.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class DeviceLiveState(
    val data: Map<String, Any?>? = null,
    val error: String? = null,
    val isLoading: Boolean = false,
    val isRestarting: Boolean = false
)

data class DashboardState(
    val groups: List<DeviceInfoGroup> = emptyList(),
    val activeGroupId: String? = null
)

class DeviceInfoViewModel(private val settingsManager: SettingsManager) : ViewModel() {
    private val _devices = mutableStateOf<List<Device>>(emptyList())
    val devices: State<List<Device>> = _devices

    private val _dashboardState = mutableStateOf(DashboardState())
    val dashboardState: State<DashboardState> = _dashboardState

    private val _liveStates = mutableStateMapOf<Long, DeviceLiveState>()
    val liveStates: Map<Long, DeviceLiveState> = _liveStates

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    private val _isUnauthorized = mutableStateOf(false)
    val isUnauthorized: State<Boolean> = _isUnauthorized

    private val _message = mutableStateOf<String?>(null)
    val message: State<String?> = _message

    private val _batchIoConfig = mutableStateOf<Map<Long, IoCommand>>(emptyMap())
    val batchIoConfig: State<Map<Long, IoCommand>> = _batchIoConfig

    private suspend fun getUrl() = settingsManager.serverUrl.first()

    private var pollingJob: Job? = null

    init {
        viewModelScope.launch {
            val savedGroups = settingsManager.groups.first()
            val savedActiveId = settingsManager.activeGroupId.first()
            val initialActiveId = if (savedGroups.any { it.id == savedActiveId }) {
                savedActiveId
            } else {
                savedGroups.firstOrNull()?.id
            }
            _dashboardState.value = DashboardState(savedGroups, initialActiveId)
            
            _batchIoConfig.value = settingsManager.batchIoConfig.first()
        }
    }

    fun clearMessage() {
        _message.value = null
    }

    fun hasGroupError(group: DeviceInfoGroup): Boolean {
        return group.deviceIds.any { id ->
            _liveStates[id]?.error != null
        }
    }

    fun selectGroup(groupId: String) {
        _dashboardState.value = _dashboardState.value.copy(activeGroupId = groupId)
        viewModelScope.launch {
            try {
                settingsManager.saveActiveGroupId(groupId)
            } catch (_: Exception) {}
        }
    }

    fun createGroup(name: String) {
        val newId = "group-${System.currentTimeMillis()}"
        val newGroup = DeviceInfoGroup(id = newId, name = name)
        val updatedGroups = listOf(newGroup) + _dashboardState.value.groups
        
        _dashboardState.value = DashboardState(updatedGroups, newId)
        
        viewModelScope.launch {
            try {
                settingsManager.saveGroups(updatedGroups)
                settingsManager.saveActiveGroupId(newId)
            } catch (_: Exception) {}
        }
    }

    fun deleteGroup(groupId: String) {
        val currentGroups = _dashboardState.value.groups
        if (currentGroups.size <= 1) return
        
        val updatedGroups = currentGroups.filter { it.id != groupId }
        val newActiveId = if (_dashboardState.value.activeGroupId == groupId) {
            updatedGroups.first().id
        } else {
            _dashboardState.value.activeGroupId
        }

        _dashboardState.value = DashboardState(updatedGroups, newActiveId)

        viewModelScope.launch {
            try {
                settingsManager.saveGroups(updatedGroups)
                if (newActiveId != null) {
                    settingsManager.saveActiveGroupId(newActiveId)
                }
            } catch (_: Exception) {}
        }
    }

    fun toggleDeviceSelection(deviceId: Long) {
        val activeId = _dashboardState.value.activeGroupId ?: return
        val updatedGroups = _dashboardState.value.groups.map { group ->
            if (group.id == activeId) {
                val currentIds = group.deviceIds
                val newIds = if (currentIds.contains(deviceId)) {
                    currentIds - deviceId
                } else {
                    currentIds + deviceId
                }
                group.copy(deviceIds = newIds)
            } else {
                group
            }
        }
        
        _dashboardState.value = _dashboardState.value.copy(groups = updatedGroups)

        viewModelScope.launch {
            try {
                settingsManager.saveGroups(updatedGroups)
            } catch (_: Exception) {}
        }
    }

    fun updateActiveGroupFields(keys: List<String>) {
        val activeId = _dashboardState.value.activeGroupId ?: return
        val updatedGroups = _dashboardState.value.groups.map { group ->
            if (group.id == activeId) {
                group.copy(columnKeys = keys)
            } else {
                group
            }
        }
        _dashboardState.value = _dashboardState.value.copy(groups = updatedGroups)
        viewModelScope.launch {
            try {
                settingsManager.saveGroups(updatedGroups)
            } catch (_: Exception) {}
        }
    }

    fun startPolling(context: Context) {
        if (pollingJob != null) return
        pollingJob = viewModelScope.launch {
            while (true) {
                refreshAll(context)
                delay(10000)
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    fun refreshAll(context: Context) {
        viewModelScope.launch {
            if (_devices.value.isEmpty()) {
                _isLoading.value = true
                _error.value = null
                try {
                    val list = RetrofitClient.getService(context, getUrl()).getDevices()
                    _devices.value = list
                } catch (e: HttpException) {
                    if (e.code() == 401) _isUnauthorized.value = true
                    _error.value = e.message ?: "Failed to load devices"
                    _isLoading.value = false
                    return@launch
                } catch (e: Exception) {
                    _error.value = e.message ?: "Unknown error"
                    _isLoading.value = false
                    return@launch
                }
            }

            val state = _dashboardState.value
            val activeGroup = state.groups.find { it.id == state.activeGroupId }
            val selectedIds = activeGroup?.deviceIds ?: emptyList()

            // Fetch live data for selected devices in parallel
            _devices.value
                .filter { selectedIds.contains(it.id) }
                .map { device ->
                    async { fetchLive(context, device.id) }
                }.awaitAll()
            _isLoading.value = false
        }
    }

    private suspend fun fetchLive(context: Context, deviceId: Long) {
        _liveStates[deviceId] = _liveStates[deviceId]?.copy(isLoading = true) ?: DeviceLiveState(isLoading = true)
        try {
            val data = RetrofitClient.getService(context, getUrl()).getLiveJson(deviceId)
            _liveStates[deviceId] = DeviceLiveState(data = data, error = null, isLoading = false)
        } catch (e: HttpException) {
            if (e.code() == 401) _isUnauthorized.value = true
            _liveStates[deviceId] = DeviceLiveState(error = "HTTP ${e.code()}", isLoading = false)
        } catch (e: Exception) {
            _liveStates[deviceId] = DeviceLiveState(error = e.message ?: "Error", isLoading = false)
        }
    }

    fun restartDevice(context: Context, deviceId: Long) {
        viewModelScope.launch {
            val current = _liveStates[deviceId] ?: DeviceLiveState()
            _liveStates[deviceId] = current.copy(isRestarting = true)
            try {
                val res = RetrofitClient.getService(context, getUrl()).restartDevice(deviceId)
                _message.value = res["message"] ?: "Restart sent"
            } catch (e: Exception) {
                _message.value = "Restart failed: ${e.message}"
            } finally {
                _liveStates[deviceId] = _liveStates[deviceId]?.copy(isRestarting = false) ?: DeviceLiveState()
            }
        }
    }

    fun batchDirectIo(context: Context, commands: List<IoCommand>) {
        viewModelScope.launch {
            _isLoading.value = true
            _message.value = "Starting Batch IO..."
            try {
                commands.forEachIndexed { index, cmd ->
                    val device = _devices.value.find { it.id == cmd.deviceId }
                    val name = device?.name ?: device?.ip ?: "#${cmd.deviceId}"
                    val ip = device?.ip
                    _message.value = "Sending to $name: ${cmd.port}=${cmd.value} (${index + 1}/${commands.size})..."
                    
                    if (!ip.isNullOrBlank()) {
                        val url = if (ip.startsWith("http")) "$ip/run" else "http://$ip/run"
                        RetrofitClient.getService(context, getUrl()).deviceDirectIo(url, cmd.value, cmd.delayMs, cmd.port)
                    } else {
                        RetrofitClient.getService(context, getUrl()).directIo(cmd.deviceId, cmd.port, cmd.value, cmd.delayMs)
                    }
                    
                    if (index < commands.size - 1 && cmd.delayMs > 0) {
                        delay(cmd.delayMs)
                    }
                }
                _message.value = "Batch IO Complete"
                
                // Save these settings as defaults
                val newConfig = _batchIoConfig.value.toMutableMap()
                commands.forEach { newConfig[it.deviceId] = it }
                _batchIoConfig.value = newConfig
                settingsManager.saveBatchIoConfig(newConfig)
                
            } catch (e: Exception) {
                _message.value = "Batch IO Failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        stopPolling()
    }
}
