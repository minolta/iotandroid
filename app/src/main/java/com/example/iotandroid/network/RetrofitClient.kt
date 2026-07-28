package com.example.iotandroid.network

import android.content.Context
import com.example.iotandroid.data.TokenManager
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private var currentBaseUrl: String? = null
    private var apiService: DeviceApiService? = null

    fun getService(context: Context, baseUrl: String = "http://192.168.88.5:888/"): DeviceApiService {
        // If baseUrl changed, we must recreate the service
        if (apiService == null || currentBaseUrl != baseUrl) {
            currentBaseUrl = baseUrl
            val tokenManager = TokenManager(context)
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(AuthInterceptor(tokenManager))
                .addInterceptor(logging)
                .build()

            val retrofit = Retrofit.Builder()
                .baseUrl(baseUrl)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()

            apiService = retrofit.create(DeviceApiService::class.java)
        }
        return apiService!!
    }
}
