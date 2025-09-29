package com.smsecurity.app.api

import com.smsecurity.app.models.FeedbackRequest
import com.smsecurity.app.models.URLAnalysisRequest
import com.smsecurity.app.models.URLAnalysisResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface SecurityApiService {
    
    @POST("analyze")
    fun analyzeUrl(@Body request: URLAnalysisRequest): Call<URLAnalysisResponse>
    
    @POST("feedback")
    fun submitFeedback(@Body request: FeedbackRequest): Call<Void>
    
    @GET("health")
    fun checkHealth(): Call<Void>
}