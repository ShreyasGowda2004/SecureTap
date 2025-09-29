# SMS Security System - Deployment Guide

## Prerequisites

- Podman (or Docker) installed
- Python 3.11+ (for local development)
- Android Studio (for Android app development)
- 4GB+ RAM for ML model training

## Quick Deployment with Podman

### 1. Build the ML Backend

```bash
cd ml-backend
podman build -t sms-ml-backend -f Containerfile .
```

### 2. Run the Backend Service

```bash
# Run with default settings
podman run -d \
  --name sms-backend \
  -p 8000:8000 \
  --health-cmd="curl -f http://localhost:8000/health || exit 1" \
  --health-interval=30s \
  sms-ml-backend

# Run with persistent storage
podman run -d \
  --name sms-backend \
  -p 8000:8000 \
  -v sms-models:/app/models/trained \
  -v sms-feedback:/app/data \
  -e LOG_LEVEL=INFO \
  sms-ml-backend
```

### 3. Verify Backend is Running

```bash
curl http://localhost:8000/health
```

Expected response:
```json
{
  "status": "healthy",
  "timestamp": "...",
  "models": {...}
}
```

## Android App Setup

### 1. Prerequisites

- Android Studio Arctic Fox or newer
- Android SDK API level 24+
- Device or emulator for testing

### 2. Configure Backend URL

Edit `android-app/app/src/main/res/values/strings.xml`:

```xml
<!-- For emulator -->
<string name="backend_url">http://10.0.2.2:8000/</string>

<!-- For real device (replace with your IP) -->
<string name="backend_url">http://YOUR_BACKEND_IP:8000/</string>
```

### 3. Build and Install

```bash
cd android-app
./gradlew assembleDebug
adb install app/build/outputs/apk/debug/app-debug.apk
```

Or use Android Studio:
1. Open `android-app` folder in Android Studio
2. Build → Make Project
3. Run → Run 'app'

### 4. Grant Permissions

When first launching the app:
1. Grant SMS permissions
2. Grant notification permissions
3. Verify "Protection Active" status

## Production Deployment

### Environment Configuration

Create a `.env` file:

```bash
# ML Backend Configuration
LOG_LEVEL=INFO
MODEL_RETRAIN_INTERVAL=24
FEEDBACK_DB_PATH=/app/data/feedback.db

# Security
API_KEY_REQUIRED=true
ALLOWED_ORIGINS=["https://yourdomain.com"]

# Performance
WORKERS=4
MAX_REQUESTS=1000
```

### Docker Compose for Production

Use the provided `podman/docker-compose.yml`:

```bash
cd podman
podman-compose up -d
```

This includes:
- ML backend service
- Nginx reverse proxy (optional)
- Volume mounts for persistence

### SSL/HTTPS Setup

For production, configure SSL:

1. Obtain SSL certificates
2. Configure Nginx reverse proxy
3. Update Android app backend URL to use HTTPS

### Monitoring

Monitor the deployment:

```bash
# Check container health
podman ps
podman healthcheck run sms-backend

# View logs
podman logs sms-backend

# Monitor resource usage
podman stats sms-backend
```

## Scaling Considerations

### Horizontal Scaling

To handle more requests:

```bash
# Run multiple backend instances
podman run -d --name sms-backend-1 -p 8001:8000 sms-ml-backend
podman run -d --name sms-backend-2 -p 8002:8000 sms-ml-backend

# Configure load balancer (Nginx, HAProxy, etc.)
```

### Database Scaling

For high feedback volume:
- Replace SQLite with PostgreSQL
- Implement database connection pooling
- Consider read replicas

### Caching

Add Redis for caching:
- Cache URL analysis results
- Store frequent model predictions
- Implement rate limiting

## Backup and Recovery

### Backup Model Data

```bash
# Backup trained models
podman cp sms-backend:/app/models/trained ./backup/models/

# Backup feedback database
podman cp sms-backend:/app/feedback.db ./backup/
```

### Restore Process

```bash
# Restore models
podman cp ./backup/models/ sms-backend:/app/models/trained/

# Restart service
podman restart sms-backend
```

## Troubleshooting

### Common Issues

**Backend not starting:**
```bash
podman logs sms-backend
# Check for Python dependency issues
```

**Android app can't connect:**
- Verify backend URL in app settings
- Check firewall settings
- Ensure backend is accessible from device network

**Models not loading:**
```bash
# Retrain models
podman exec sms-backend python train_models.py
```

**High memory usage:**
- Reduce model complexity in `train_models.py`
- Implement model compression
- Scale horizontally instead of vertically