# SMS Security System - API Documentation

## Overview

The SMS Security API provides machine learning-powered analysis of URLs found in SMS messages to detect phishing and suspicious content.

## Base URL

```
http://localhost:8000
```

## Authentication

Currently, no authentication is required. In production, implement proper API authentication.

## Endpoints

### Health Check

**GET** `/health`

Check the API health and model status.

**Response:**
```json
{
  "status": "healthy",
  "timestamp": "2024-01-01T12:00:00",
  "models": {
    "models_loaded": true,
    "supervised_model": "RandomForestClassifier",
    "anomaly_detector": "IsolationForest"
  }
}
```

### Analyze URL

**POST** `/analyze`

Analyze a URL for security threats using both supervised classification and unsupervised anomaly detection.

**Request Body:**
```json
{
  "url": "https://example.com/suspicious-link",
  "sms_content": "Click here to verify your account: https://example.com/suspicious-link",
  "sender_info": "+1234567890"
}
```

**Response:**
```json
{
  "url": "https://example.com/suspicious-link",
  "risk_level": "Suspicious",
  "confidence": 0.75,
  "supervised_score": 0.68,
  "anomaly_score": 0.82,
  "features": {
    "url_length": 45,
    "has_suspicious_keywords": 1,
    "is_https": 1,
    "has_suspicious_tld": 0
  },
  "timestamp": "2024-01-01T12:00:00",
  "recommendations": [
    "Exercise caution before clicking",
    "Verify the sender",
    "Check URL carefully for typos"
  ]
}
```

**Risk Levels:**
- `Safe`: URL appears legitimate
- `Suspicious`: URL has some concerning characteristics
- `Phishing`: High probability of phishing attempt

### Submit Feedback

**POST** `/feedback`

Submit user feedback to improve model accuracy.

**Request Body:**
```json
{
  "url": "https://example.com/link",
  "predicted_label": "Safe",
  "actual_label": "Phishing",
  "user_id": "anonymous",
  "additional_info": "This was actually a phishing attempt"
}
```

**Response:**
```json
{
  "message": "Feedback received",
  "feedback_id": "uuid-string",
  "timestamp": "2024-01-01T12:00:00"
}
```

### Model Status

**GET** `/models/status`

Get detailed model status and performance metrics.

**Response:**
```json
{
  "models_loaded": true,
  "supervised_model": "RandomForestClassifier",
  "anomaly_detector": "IsolationForest",
  "last_updated": "2024-01-01T12:00:00",
  "feature_importance": {
    "feature_0": 0.15,
    "feature_1": 0.12
  }
}
```

### Trigger Retraining (Admin)

**POST** `/models/retrain`

Trigger model retraining with collected feedback data.

**Response:**
```json
{
  "message": "Retraining initiated",
  "result": "success",
  "timestamp": "2024-01-01T12:00:00"
}
```

## Error Responses

All endpoints may return these error responses:

**400 Bad Request:**
```json
{
  "detail": "Invalid request data"
}
```

**500 Internal Server Error:**
```json
{
  "detail": "Analysis failed"
}
```

## Rate Limiting

Consider implementing rate limiting in production to prevent abuse.

## Security Considerations

- Use HTTPS in production
- Implement proper authentication
- Validate and sanitize all inputs
- Log security events
- Consider API versioning for future updates