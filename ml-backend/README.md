# ML Backend - SMS URL Security Service

Python-based ML service for real-time URL security analysis using both supervised and unsupervised learning.

## Features

- **Supervised Classification**: Random Forest model for phishing URL detection
- **Unsupervised Anomaly Detection**: Isolation Forest for suspicious URL detection
- **Real-time API**: FastAPI endpoints for URL analysis
- **Training Pipeline**: Automated model training and validation
- **Feedback System**: User feedback collection for model improvement

## API Endpoints

- `POST /analyze` - Analyze URL for security threats
- `POST /feedback` - Submit user feedback
- `GET /health` - Health check endpoint
- `GET /models/status` - Model status and metrics

## Setup

```bash
pip install -r requirements.txt
python train_models.py
uvicorn main:app --host 0.0.0.0 --port 8000
```

## Container Deployment

```bash
podman build -t sms-ml-backend .
podman run -p 8000:8000 sms-ml-backend
```