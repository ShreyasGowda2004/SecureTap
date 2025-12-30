package com.smsecurity.app.models

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class ThreatLog(
    var id: Long = 0,
    var url: String = "",
    @SerializedName("risk_level")
    var riskLevel: String = "",
    var confidence: Float = 0.0f,
    var sender: String = "",
    var message: String = "",
    var timestamp: Long = 0,
    var recommendations: List<String> = emptyList(),
    var error: String? = null,
    var userFeedback: String? = null
) : Serializable {
    
    fun getFormattedTimestamp(): String {
        return android.text.format.DateFormat.format("MMM dd, yyyy HH:mm", timestamp).toString()
    }
    
    fun getRiskColor(): Int {
        return when (riskLevel.uppercase()) {
            "HIGH", "PHISHING" -> android.graphics.Color.RED
            "MEDIUM", "SUSPICIOUS" -> android.graphics.Color.parseColor("#FF9800")
            "LOW" -> android.graphics.Color.parseColor("#FFC107")
            "SAFE" -> android.graphics.Color.GREEN
            else -> android.graphics.Color.GRAY
        }
    }
    
    fun isHighRisk(): Boolean {
        return riskLevel.uppercase() in listOf("HIGH", "MEDIUM", "PHISHING", "SUSPICIOUS")
    }
}