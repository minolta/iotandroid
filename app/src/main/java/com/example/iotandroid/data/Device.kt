package com.example.iotandroid.data

data class Device(
    val id: Long = 0,
    val name: String? = null,
    val code: String? = null,
    val ip: String? = null,
    val mac: String? = null,
    val description: String? = null,
    val version: String? = null,
    val lastupdate: String? = null,
    val lastcheckin: String? = null,
    val lastuptime: Long? = null,
)
