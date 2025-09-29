# SecureTap - SMS Security System

A comprehensive SMS security solution with Android app and ML-powered backend for detecting phishing URLs in real-time.

## Project Structure

```
├── android-app/           # Android application
│   ├── app/src/main/     # Main source code
│   ├── build.gradle      # Build configuration
│   └── README.md         # Android app documentation
├── ml-backend/           # Python ML service
│   ├── models/           # ML model implementations
│   ├── tests/            # Unit tests
│   ├── main.py           # FastAPI application
│   ├── train_models.py   # Model training pipeline
│   └── Containerfile     # Podman/Docker configuration
├── podman/               # Container orchestration
│   ├── docker-compose.yml
│   └── README.md
└── docs/                 # Documentation
    ├── API.md            # API documentation
    ├── DEPLOYMENT.md     # Deployment guide
    └── ML_PIPELINE.md    # ML model documentation
```

## Features

### Android App
- **Real-time SMS Monitoring**: Automatically intercepts incoming SMS messages
- **URL Extraction**: Uses regex patterns to extract URLs from message content
- **Security Analysis**: Sends URLs to ML backend for threat assessment
- **Real-time Notifications**: Alerts users about phishing and suspicious URLs
- **User Feedback**: Collect user feedback for model improvement
- **Privacy Protection**: Local processing with secure API communication

### ML Backend
- **Dual-Model Architecture**: 
  - Supervised classification (Random Forest) for phishing detection
  - Unsupervised anomaly detection (Isolation Forest) for novel threats
- **Feature Engineering**: 20+ URL structural and semantic features
- **Real-time API**: FastAPI endpoints for URL analysis and feedback
- **Training Pipeline**: Automated model training with synthetic data generation
- **Feedback Loop**: Continuous learning from user corrections
- **Containerized Deployment**: Ready for production with Podman/Docker

## Quick Start

### 1. Deploy ML Backend

```bash
# Build and run with Podman
cd ml-backend
podman build -t sms-ml-backend -f Containerfile .
podman run -d -p 8000:8000 --name sms-backend sms-ml-backend

# Verify deployment
curl http://localhost:8000/health
```

### 2. Build Android App

```bash
# Open in Android Studio or build via CLI
cd android-app
./gradlew assembleDebug

# Update backend URL in app/src/main/res/values/strings.xml
# For emulator: http://10.0.2.2:8000/
# For device: http://YOUR_IP:8000/
```

### 3. Test the System

1. Install app on Android device/emulator
2. Grant SMS and notification permissions
3. Send test SMS with URL to the device
4. Verify threat detection and notifications

## API Endpoints

- `POST /analyze` - Analyze URL for threats
- `POST /feedback` - Submit user feedback
- `GET /health` - System health check
- `GET /models/status` - Model status and metrics

## Technology Stack

**Backend:**
- Python 3.11, FastAPI, scikit-learn
- Random Forest, Isolation Forest
- SQLite for feedback storage
- Podman/Docker containerization

**Android:**
- Kotlin, Android SDK API 24+
- Retrofit for API communication
- Material Design 3 UI
- Background SMS processing

**ML Pipeline:**
- Feature engineering from URL structure
- Synthetic data generation
- Cross-validation and metrics tracking
- Continuous learning from feedback

## Documentation

- [API Documentation](docs/API.md) - Complete API reference
- [Deployment Guide](docs/DEPLOYMENT.md) - Production deployment
- [ML Pipeline](docs/ML_PIPELINE.md) - Model architecture and training
- [Android App](android-app/README.md) - App setup and features
- [ML Backend](ml-backend/README.md) - Backend configuration

## Security Features

- **Real-time Threat Detection**: Immediate analysis of SMS URLs
- **Multi-layer Classification**: Both supervised and unsupervised models
- **User Privacy**: No SMS content stored, only URLs analyzed
- **Feedback Integration**: User corrections improve model accuracy
- **Production Ready**: Containerized, scalable, with health monitoring

## Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## License

This project is licensed under the MIT License - see the LICENSE file for details.

## Support

For support and questions:
- Create an issue for bug reports
- Check documentation in the `docs/` folder
- Review component README files for specific setup help