package com.example.iotandroid.network

import com.example.iotandroid.data.Device
import com.example.iotandroid.data.Job
import com.example.iotandroid.data.JobType
import com.example.iotandroid.data.KillTaskResponse
import com.example.iotandroid.data.LoginRequest
import com.example.iotandroid.data.RunningTasksResponse
import com.example.iotandroid.data.SearchOption
import com.example.iotandroid.data.TokenResponse
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query
import retrofit2.http.Url

interface DeviceApiService {
    @POST("rest/iot/auth/login")
    suspend fun login(@Body request: LoginRequest): TokenResponse

    @GET("rest/iot/device/list")
    suspend fun getDevices(): List<Device>

    @POST("rest/iot/device/sn")
    suspend fun searchDevices(@Body option: SearchOption): List<Device>

    @POST("rest/iot/device/edit")
    suspend fun editDevice(@Body device: Device): Device

    @GET("rest/iot/device/live-json/{id}")
    suspend fun getLiveJson(@Path("id") id: Long): Map<String, Any?>

    @POST("rest/iot/device/restart/{id}")
    suspend fun restartDevice(@Path("id") id: Long): Map<String, String>

    @POST("rest/iot/device/io/{id}")
    suspend fun directIo(
        @Path("id") id: Long,
        @Query("port") port: String,
        @Query("value") value: Int,
        @Query("delay") delay: Long? = null
    ): Map<String, Any>

    @GET
    suspend fun deviceDirectIo(
        @Url url: String,
        @Query("value") value: Int,
        @Query("delay") delay: Long? = null,
        @Query("port") port: String
    ): Map<String, Any>

    @GET("rest/iot/job/list")
    suspend fun getJobs(): List<Job>

    @GET("rest/iot/job/jobtype/list")
    suspend fun getJobTypes(): List<JobType>

    @POST("rest/iot/job/sn")
    suspend fun searchJobs(@Body option: SearchOption): List<Job>

    @POST("rest/iot/job/edit")
    suspend fun editJob(@Body job: Job): Job

    @POST("rest/iot/task/directrun/{jobId}")
    suspend fun directRun(@Path("jobId") jobId: Long): Map<String, Any>

    @GET("rest/iot/task/running")
    suspend fun getRunningTasks(@Query("jobType") jobType: String? = null): RunningTasksResponse

    @POST("rest/iot/task/kill/{jobId}")
    suspend fun killTask(@Path("jobId") jobId: Long): KillTaskResponse
}
