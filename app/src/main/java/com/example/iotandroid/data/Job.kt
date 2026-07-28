package com.example.iotandroid.data

data class Job(
    val id: Long = 0,
    val name: String? = null,
    val description: String? = null,
    val device: Device? = null,
    val device_id: Long? = null,
    val jobtype: JobType? = null,
    val jobtype_id: Long? = null,
    val enable: Boolean? = true,
    val enable_logs: Boolean? = false,
    val runtime: Long? = null,
    val waittime: Long? = null,
    val stimes: String? = null,
    val etimes: String? = null,
    val shumid: String? = null,
    val ehumid: String? = null,
    val ports: List<JobPort>? = null,
    val pumps: List<JobPump>? = null,
    val sensors: List<JobSensor>? = null,
)

data class JobPort(
    val id: Long = 0,
    val device: Device? = null,
    val device_id: Long? = null,
    val port: String? = null,
    val logic: String? = null,
    val value: Int? = null,
    val runtime: Long? = null,
    val waittime: Long? = null,
    val enable: Boolean? = true,
    val sortOrder: Int? = 0,
)

data class JobPump(
    val id: Long = 0,
    val device: Device? = null,
    val device_id: Long? = null,
    val port: String? = null,
    val logic: String? = null,
    val value: Int? = 1,
    val runtime: Long? = null,
    val enable: Boolean? = true,
    val sortOrder: Int? = 0,
)

data class JobSensor(
    val id: Long = 0,
    val device: Device? = null,
    val device_id: Long? = null,
    val name: String? = null,
    val sensorType: String? = "humidity",
    val readPath: String? = "/",
    val enable: Boolean? = true,
    val sortOrder: Int? = 0,
)

data class JobType(
    val id: Long = 0,
    val name: String? = null,
    val description: String? = null,
)

data class JobGroup(
    val id: Long = 0,
    val name: String? = null,
)
