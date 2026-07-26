package com.example.iotandroid.data

data class DeviceInfoGroup(
    val id: String,
    val name: String,
    val deviceIds: List<Long> = emptyList(),
    val columnKeys: List<String> = listOf("uptime", "v", "i", "h", "t")
)
