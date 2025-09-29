# Podman Configuration for SMS Security System

This directory contains Podman configurations for containerizing the SMS security system.

## Build and Run ML Backend

```bash
# Build the ML backend container
podman build -t sms-ml-backend -f ../ml-backend/Containerfile ../ml-backend

# Run the container
podman run -d \
  --name sms-backend \
  -p 8000:8000 \
  --health-cmd="curl -f http://localhost:8000/health || exit 1" \
  --health-interval=30s \
  sms-ml-backend

# Check container status
podman ps
podman logs sms-backend

# Test the API
curl http://localhost:8000/health
```

## Pod Configuration

For production deployment, you can use Podman pods:

```bash
# Create a pod for the SMS security system
podman pod create --name sms-security-pod -p 8000:8000

# Run ML backend in the pod
podman run -d \
  --pod sms-security-pod \
  --name ml-backend \
  sms-ml-backend

# Add monitoring or other services to the same pod as needed
```

## Environment Variables

Set these environment variables for production:

- `LOG_LEVEL`: Logging level (INFO, DEBUG, WARNING, ERROR)
- `MODEL_RETRAIN_INTERVAL`: Hours between model retraining
- `FEEDBACK_DB_PATH`: Path to feedback database

## Persistent Storage

For production, mount volumes for data persistence:

```bash
podman run -d \
  --name sms-backend \
  -p 8000:8000 \
  -v sms-models:/app/models/trained \
  -v sms-feedback:/app/data \
  sms-ml-backend
```

## Container Registry

To push to a registry:

```bash
podman tag sms-ml-backend localhost:5000/sms-ml-backend:latest
podman push localhost:5000/sms-ml-backend:latest
```