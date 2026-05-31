package com.medipredict.network

import com.google.gson.annotations.SerializedName
import com.medipredict.models.PredictionResponse
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Request body sent to the prediction endpoint.
 */
data class PredictionRequest(
    @SerializedName("symptoms") val symptoms: List<String>
)

/**
 * Retrofit service interface for the MediPredict ML backend.
 * Base URL is configured in ApiClient.
 */
interface ApiService {

    /**
     * POST /predict
     * Sends a list of symptom strings and receives the predicted disease + metadata.
     */
    @POST("predict")
    suspend fun predict(@Body request: PredictionRequest): PredictionResponse
}
