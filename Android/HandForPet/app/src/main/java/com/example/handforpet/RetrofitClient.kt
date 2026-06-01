package com.example.handforpet

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Файл: RetrofitClient.kt (с Interceptor)
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import android.content.Context
import android.content.SharedPreferences

object RetrofitClient {
    private const val BASE_URL = "http://192.168.3.12:5000/"
    private var jwtToken: String? = null // Храним токен

    fun setToken(token: String?) {
        jwtToken = token
    }

    // Interceptor для добавления заголовка Authorization
    private val authInterceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val requestBuilder = originalRequest.newBuilder()

        if (jwtToken != null) {
            requestBuilder.header("Authorization", "Bearer $jwtToken")
        }

        val request = requestBuilder.build()
        chain.proceed(request)
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .build()

    val instance: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient) // Добавляем наш interceptor
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}