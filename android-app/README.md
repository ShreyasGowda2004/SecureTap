# Android SMS Security App

Real-time SMS monitoring application written in **Kotlin** that detects suspicious URLs and alerts users to potential phishing attempts.

## Features

- **SMS Monitoring**: Real-time SMS reading with URL extraction using Kotlin coroutines
- **Security Analysis**: Integration with ML backend for URL risk assessment
- **User Notifications**: Real-time alerts for suspicious content with Material Design 3
- **Feedback System**: User feedback collection for model improvement
- **Privacy Protection**: Local SMS processing with secure API communication

## Architecture

- **MainActivity**: Main app interface and navigation (Kotlin)
- **SMSReceiver**: Broadcast receiver for incoming SMS (Kotlin)
- **URLExtractor**: Object for extracting URLs from SMS content (Kotlin)
- **SecurityAPI**: API client for backend communication using Retrofit2 (Kotlin)
- **NotificationManager**: User alert system with modern notifications (Kotlin)

## Technology Stack

- **Language**: Kotlin
- **UI**: Material Design 3, ViewBinding
- **Networking**: Retrofit2 with Gson converter
- **Architecture**: MVVM pattern ready
- **Permissions**: EasyPermissions library
- **Background Processing**: Android Services

## Setup

1. Open project in Android Studio Arctic Fox or newer
2. Update `backend_url` in `strings.xml` with your ML backend URL:
   ```xml
   <!-- For emulator -->
   <string name="backend_url">http://10.0.2.2:8000/</string>
   
   <!-- For real device -->  
   <string name="backend_url">http://YOUR_IP:8000/</string>
   ```
3. Build and install on device:
   ```bash
   ./gradlew assembleDebug
   ```
4. Grant SMS permissions when prompted

## Kotlin Features Used

- **Data Classes**: Clean model definitions with automatic equals/hashCode
- **Object Declarations**: Singleton URLExtractor utility
- **Extension Functions**: String utilities and view helpers
- **Null Safety**: Safe handling of SMS data and API responses
- **Lambda Expressions**: Concise callback handling
- **Smart Casts**: Automatic type casting in conditionals

## Permissions Required

- `android.permission.RECEIVE_SMS`: Read incoming SMS
- `android.permission.READ_SMS`: Access SMS content
- `android.permission.INTERNET`: Communicate with backend API
- `android.permission.POST_NOTIFICATIONS`: Show security alerts (Android 13+)

## API Integration

The app communicates with the ML backend via REST API using Retrofit2:

```kotlin
interface SecurityApiService {
    @POST("analyze")
    fun analyzeUrl(@Body request: URLAnalysisRequest): Call<URLAnalysisResponse>
    
    @POST("feedback")
    fun submitFeedback(@Body request: FeedbackRequest): Call<Void>
}
```

## Project Structure

```
app/src/main/kotlin/com/smsecurity/app/
├── MainActivity.kt                    # Main activity
├── adapters/
│   └── ThreatLogAdapter.kt           # RecyclerView adapter
├── api/
│   ├── SecurityApiClient.kt          # Retrofit client
│   └── SecurityApiService.kt         # API interface
├── models/
│   ├── URLAnalysisRequest.kt         # Request data class
│   ├── URLAnalysisResponse.kt        # Response data class
│   ├── ThreatLog.kt                  # Threat log data class
│   └── FeedbackRequest.kt            # Feedback data class
├── receivers/
│   └── SMSReceiver.kt                # SMS broadcast receiver
├── services/
│   ├── URLAnalysisService.kt         # Background analysis
│   └── NotificationService.kt        # Threat notifications
└── utils/
    ├── URLExtractor.kt               # URL extraction object
    └── ThreatLogManager.kt           # Local data management
```

## Building and Testing

```bash
# Build debug APK
./gradlew assembleDebug

# Run unit tests
./gradlew testDebugUnitTest

# Install on connected device
./gradlew installDebug

# Build release APK (requires signing)
./gradlew assembleRelease
```

## Key Kotlin Improvements

1. **Reduced Boilerplate**: Data classes eliminate getter/setter code
2. **Null Safety**: Compile-time null checking prevents crashes
3. **Concise Syntax**: Lambda expressions and extension functions
4. **Interoperability**: Seamless integration with existing Android APIs
5. **Coroutines Ready**: Easy upgrade path for async operations

## Future Enhancements

- **Coroutines**: Replace callbacks with suspend functions
- **Room Database**: Replace in-memory storage with persistent DB
- **Compose UI**: Modern declarative UI framework
- **Hilt/Dagger**: Dependency injection
- **ViewModel**: Proper MVVM architecture with lifecycle awareness