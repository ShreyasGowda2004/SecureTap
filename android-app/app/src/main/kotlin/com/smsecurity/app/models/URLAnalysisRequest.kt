package com.smsecurity.app.models

import com.google.gson.annotations.SerializedName

data class URLAnalysisRequest(
    var url: String = "",
    @SerializedName("sms_content")
    var smsContent: String = "",
    @SerializedName("sender_info")
    var senderInfo: String = ""
)