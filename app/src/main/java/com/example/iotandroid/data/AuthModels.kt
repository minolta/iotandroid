package com.example.iotandroid.data

data class LoginRequest(
    val username: String,
    val password: String,
)

data class TokenResponse(
    val access_token: String,
    val token_type: String = "Bearer",
    val expires_in: Long,
)
