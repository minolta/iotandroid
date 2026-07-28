package com.example.iotandroid.ui

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iotandroid.data.RunningTasksResponse
import com.example.iotandroid.data.SettingsManager
import com.example.iotandroid.network.RetrofitClient
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException

class TaskViewModel(private val settingsManager: SettingsManager) : ViewModel() {
    private val _response = mutableStateOf<RunningTasksResponse?>(null)
    val response: State<RunningTasksResponse?> = _response

    private suspend fun getUrl() = settingsManager.serverUrl.first()

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    private val _isUnauthorized = mutableStateOf(false)
    val isUnauthorized: State<Boolean> = _isUnauthorized

    private var pollingJob: Job? = null

    fun startPolling(context: Context) {
        if (pollingJob != null) return
        pollingJob = viewModelScope.launch {
            while (true) {
                fetchRunningTasks(context)
                delay(2000)
            }
        }
    }

    fun stopPolling() {
        pollingJob?.cancel()
        pollingJob = null
    }

    private suspend fun fetchRunningTasks(context: Context) {
        _error.value = null
        try {
            _response.value = RetrofitClient.getService(context, getUrl()).getRunningTasks()
        } catch (e: HttpException) {
            if (e.code() == 401) {
                _isUnauthorized.value = true
            }
            _error.value = e.message ?: "Polling Error"
        } catch (e: Exception) {
            _error.value = e.message ?: "Unknown error"
        }
    }

    fun killTask(context: Context, jobId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                RetrofitClient.getService(context, getUrl()).killTask(jobId)
                fetchRunningTasks(context)
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    _isUnauthorized.value = true
                }
                _error.value = "Kill failed: ${e.message}"
            } catch (e: Exception) {
                _error.value = "Error: ${e.message}"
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
