package com.example.iotandroid.ui

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iotandroid.data.SettingsManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ConfigViewModel(private val settingsManager: SettingsManager) : ViewModel() {
    private val _serverUrl = mutableStateOf(SettingsManager.DEFAULT_SERVER_URL)
    val serverUrl: State<String> = _serverUrl

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _message = mutableStateOf<String?>(null)
    val message: State<String?> = _message

    init {
        viewModelScope.launch {
            _serverUrl.value = settingsManager.serverUrl.first()
        }
    }

    fun setServerUrl(url: String) {
        _serverUrl.value = url
    }

    fun saveConfig() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                settingsManager.saveServerUrl(_serverUrl.value)
                _message.value = "Configuration saved"
            } catch (e: Exception) {
                _message.value = "Save failed: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun clearMessage() {
        _message.value = null
    }
}
