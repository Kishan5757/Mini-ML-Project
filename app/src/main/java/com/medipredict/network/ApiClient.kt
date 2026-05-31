package com.medipredict.network

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * ApiClient — singleton Retrofit instance.
 *
 * ┌──────────────────────────────────────────────────────────────┐
 * │  CONFIGURE BASE_URL to point at your Flask / FastAPI server  │
 * │  • Android Emulator  →  http://10.0.2.2:5000/               │
 * │  • Physical device   →  http://<your-local-IP>:5000/         │
 * │  • Deployed server   →  https://your-api.example.com/        │
 * └──────────────────────────────────────────────────────────────┘
 */
object ApiClient {

    private const val BASE_URL = "http://10.0.2.2:5000/"   // ← change for real device / deployment
    private const val TIMEOUT_SECONDS = 30L

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .readTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val apiService: ApiService = retrofit.create(ApiService::class.java)
}
