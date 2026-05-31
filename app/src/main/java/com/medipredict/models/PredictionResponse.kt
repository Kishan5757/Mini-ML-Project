package com.medipredict.models

import com.google.gson.annotations.SerializedName

/**
 * PredictionResponse — matches the JSON returned by the Flask/FastAPI backend.
 *
 * Example JSON:
 * {
 *   "disease": "Influenza",
 *   "confidence": 0.87,
 *   "medicines": ["Paracetamol", "Ibuprofen"],
 *   "diet": ["Drink plenty of fluids", "Eat light meals"],
 *   "precautions": ["Rest at home", "Avoid crowded places"]
 * }
 */
data class PredictionResponse(
    @SerializedName("disease")    val disease:     String,
    @SerializedName("confidence") val confidence:  Double,
    @SerializedName("medicines")  val medicines:   List<String>,
    @SerializedName("diet")       val diet:        List<String>,
    @SerializedName("precautions")val precautions: List<String>
)
