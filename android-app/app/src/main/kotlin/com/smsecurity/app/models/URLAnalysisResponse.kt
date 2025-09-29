package com.smsecurity.app.models

import com.google.gson.annotations.SerializedName

data class URLAnalysisResponse(
    val url: String,
    @SerializedName("is_malicious")
    val isMalicious: Boolean,
    val confidence: Float,
    @SerializedName("risk_factors")
    val riskFactors: List<String>,
    @SerializedName("supervised_score")
    val supervisedScore: Float,
    @SerializedName("anomaly_score")
    val anomalyScore: Float,
    @SerializedName("rule_based_score")
    val ruleBasedScore: Float,
    @SerializedName("combined_score")
    val combinedScore: Float,
    @SerializedName("url_features")
    val urlFeatures: Map<String, Any>?,
    val timestamp: String
)