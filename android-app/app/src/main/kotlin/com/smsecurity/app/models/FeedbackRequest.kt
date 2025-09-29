package com.smsecurity.app.models

import com.google.gson.annotations.SerializedName

data class FeedbackRequest(
    val url: String,
    @SerializedName("predicted_label")
    val predictedLabel: String,
    @SerializedName("actual_label")
    val actualLabel: String,
    @SerializedName("user_id")
    val userId: String = "anonymous",
    @SerializedName("additional_info")
    val additionalInfo: String = ""
)