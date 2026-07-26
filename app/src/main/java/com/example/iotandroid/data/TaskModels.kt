package com.example.iotandroid.data

data class RunningTask(
    val jobId: Long,
    val jobName: String? = null,
    val deviceId: Long? = null,
    val deviceName: String? = null,
    val jobTypeName: String? = null,
    val running: Boolean,
    val state: String? = null,
    val startedAt: String? = null,
)

data class HeapMemoryInfo(
    val usedBytes: Long,
    val maxBytes: Long,
    val committedBytes: Long,
)

data class RunningTasksResponse(
    val activeCount: Int,
    val bufferSize: Int,
    val heapMemory: HeapMemoryInfo? = null,
    val tasks: List<RunningTask> = emptyList(),
)

data class KillTaskResponse(
    val jobId: Long,
    val killed: Boolean,
)
