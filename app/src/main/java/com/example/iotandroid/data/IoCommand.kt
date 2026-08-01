package com.example.iotandroid.data

data class IoCommand(
    val deviceId: Long,
    val port: String,
    val value: Int,
    val delayMs: Long
)
