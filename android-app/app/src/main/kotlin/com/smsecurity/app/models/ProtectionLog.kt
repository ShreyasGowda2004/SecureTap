package com.smsecurity.app.models

data class ProtectionLog(
    val id: String,
    val action: String, // SMS_SCANNED, URL_ANALYZED, THREAT_BLOCKED, etc.
    val details: String,
    val timestamp: String,
    val severity: String // INFO, WARNING, HIGH
)