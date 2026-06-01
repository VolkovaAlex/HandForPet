package com.example.handforpet

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface ApiService {

    @GET("device/status")
    fun getDeviceStatus(): Call<DeviceStatus>

    @POST("device/control")
    fun sendControlCommand(@Body command: ControlCommand): Call<Map<String, String>> // Void, если сервер ничего не возвращает
}