package com.smsecurity.app.config

object ApiConfig {
    // Environment configurations
    object Environment {
        const val LOCAL_EMULATOR = "local_emulator"
        const val LOCAL_DEVICE = "local_device"
        const val PRODUCTION = "production"
    }
    
    // Current environment - Change this for different deployments
    const val CURRENT_ENVIRONMENT = Environment.LOCAL_EMULATOR
    
    // Base URLs for different environments
    private const val LOCAL_EMULATOR_URL = "http://10.0.2.2:8000/"
    private const val LOCAL_DEVICE_URL = "http://192.168.1.100:8000/" // Replace with your actual IP
    private const val PRODUCTION_URL = "https://your-app-name.railway.app/" // Replace with your Railway URL
    
    val baseUrl: String
        get() = when (CURRENT_ENVIRONMENT) {
            Environment.LOCAL_EMULATOR -> LOCAL_EMULATOR_URL
            Environment.LOCAL_DEVICE -> LOCAL_DEVICE_URL
            Environment.PRODUCTION -> PRODUCTION_URL
            else -> LOCAL_EMULATOR_URL
        }
    
    // Network configuration
    const val CONNECTION_TIMEOUT = 30L // seconds
    const val READ_TIMEOUT = 30L // seconds
    const val WRITE_TIMEOUT = 30L // seconds
    
    // Feature flags
    const val ENABLE_LOGGING = true
    const val OFFLINE_MODE_ENABLED = false
}