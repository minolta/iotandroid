package com.example.iotandroid.ui

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.iotandroid.data.Job
import com.example.iotandroid.data.JobType
import com.example.iotandroid.data.SearchOption
import com.example.iotandroid.data.SettingsManager
import com.example.iotandroid.network.RetrofitClient
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException

class JobViewModel(private val settingsManager: SettingsManager) : ViewModel() {
    private val _jobs = mutableStateOf<List<Job>>(emptyList())
    val jobs: State<List<Job>> = _jobs

    private val _jobTypes = mutableStateOf<List<JobType>>(emptyList())
    val jobTypes: State<List<JobType>> = _jobTypes

    private suspend fun getUrl() = settingsManager.serverUrl.first()

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _error = mutableStateOf<String?>(null)
    val error: State<String?> = _error

    private val _isUnauthorized = mutableStateOf(false)
    val isUnauthorized: State<Boolean> = _isUnauthorized

    private val _message = mutableStateOf<String?>(null)
    val message: State<String?> = _message

    private val _searchQuery = mutableStateOf("")
    val searchQuery: State<String> = _searchQuery

    private val _editingJob = mutableStateOf<Job?>(null)
    val editingJob: State<Job?> = _editingJob

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setEditingJob(job: Job?) {
        _editingJob.value = job
    }

    fun clearMessage() {
        _message.value = null
    }

    fun fetchJobs(context: Context) {
        if (_searchQuery.value.isNotEmpty()) {
            searchJobs(context, _searchQuery.value)
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _isUnauthorized.value = false
            try {
                _jobs.value = RetrofitClient.getService(context, getUrl()).getJobs()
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

    fun fetchJobTypes(context: Context) {
        viewModelScope.launch {
            try {
                _jobTypes.value = RetrofitClient.getService(context, getUrl()).getJobTypes()
            } catch (_: Exception) {}
        }
    }

    fun searchJobs(context: Context, query: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _isUnauthorized.value = false
            try {
                _jobs.value = RetrofitClient.getService(context, getUrl()).searchJobs(SearchOption(search = query))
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

    fun saveJob(context: Context, job: Job, onComplete: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            try {
                RetrofitClient.getService(context, getUrl()).editJob(job)
                fetchJobs(context)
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

    fun directRun(context: Context, jobId: Long) {
        viewModelScope.launch {
            _isLoading.value = true
            _message.value = null
            try {
                val response = RetrofitClient.getService(context, getUrl()).directRun(jobId)
                _message.value = response["message"] as? String ?: "Job started"
            } catch (e: HttpException) {
                if (e.code() == 401) {
                    _isUnauthorized.value = true
                }
                _message.value = "Failed: ${e.message}"
            } catch (e: Exception) {
                _message.value = "Error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun findAndEditJob(context: Context, jobId: Long, onFound: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                // Refresh list if empty
                if (_jobs.value.isEmpty()) {
                    _jobs.value = RetrofitClient.getService(context, getUrl()).getJobs()
                }
                
                val job = _jobs.value.find { it.id == jobId }
                if (job != null) {
                    _editingJob.value = job
                    onFound()
                } else {
                    _error.value = "Job #$jobId not found"
                }
            } catch (e: Exception) {
                _error.value = "Error fetching job: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }
}
