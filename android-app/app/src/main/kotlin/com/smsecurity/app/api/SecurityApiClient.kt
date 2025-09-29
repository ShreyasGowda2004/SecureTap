package com.smsecurity.app.api

import com.smsecurity.app.config.ApiConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class SecurityApiClient {
    val securityApi: SecurityApiService
    
    init {
        // Create OkHttp client with configuration
        val clientBuilder = OkHttpClient.Builder()
            .connectTimeout(ApiConfig.CONNECTION_TIMEOUT, TimeUnit.SECONDS)
            .readTimeout(ApiConfig.READ_TIMEOUT, TimeUnit.SECONDS)
            .writeTimeout(ApiConfig.WRITE_TIMEOUT, TimeUnit.SECONDS)
        
        // Add logging interceptor if enabled
        if (ApiConfig.ENABLE_LOGGING) {
            val loggingInterceptor = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
            clientBuilder.addInterceptor(loggingInterceptor)
        }
        
        val client = clientBuilder.build()
        
        // Create Retrofit instance with dynamic base URL
        val retrofit = Retrofit.Builder()
            .baseUrl(ApiConfig.baseUrl)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        
        securityApi = retrofit.create(SecurityApiService::class.java)
    }
}