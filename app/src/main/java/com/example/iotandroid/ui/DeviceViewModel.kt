package com.example.iotandroid.ui

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iotandroid.data.Device
import com.example.iotandroid.data.SearchOption
import com.example.iotandroid.data.SettingsManager
import com.example.iotandroid.network.RetrofitClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException

class DeviceViewModel(private val settingsManager: SettingsManager) : ViewModel() {
    private val _devices = mutableStateOf<List<Device>>(emptyList())
    val devices: State<List<Device>> = _devices

    private suspend fun getUrl() = settingsManager.serverUrl.first()

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    private val _isUnauthorized = mutableStateOf(false)
    val isUnauthorized: State<Boolean> = _isUnauthorized

    private val _searchQuery = mutableStateOf("")
    val searchQuery: State<String> = _searchQuery

    private val _editingDevice = mutableStateOf<Device?>(null)
    val editingDevice: State<Device?> = _editingDevice

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setEditingDevice(device: Device?) {
        _editingDevice.value = device
    }

    fun fetchDevices(context: Context) {
        if (_searchQuery.value.isNotEmpty()) {
            searchDevices(context, _searchQuery.value)
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _isUnauthorized.value = false
            try {
                _devices.value = RetrofitClient.getService(context, getUrl()).getDevices()
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    _isUnauthorized.value = true
                }
                _error.value = e.message ?: "HTTP Error"
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun searchDevices(context: Context, query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _isUnauthorized.value = false
            try {
                _devices.value = RetrofitClient.getService(context, getUrl()).searchDevices(SearchOption(search = query))
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    _isUnauthorized.value = true
                }
                _error.value = e.message ?: "Search Error"
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun saveDevice(context: Context, device: Device, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                RetrofitClient.getService(context, getUrl()).editDevice(device)
                fetchDevices(context)
                onComplete()
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    _isUnauthorized.value = true
                }
                _error.value = e.message ?: "Save failed"
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
