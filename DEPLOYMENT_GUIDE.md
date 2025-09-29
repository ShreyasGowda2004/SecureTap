# 🚀 SecureTap Deployment Guide

## Current Status
- **Development**: ✅ Running locally on localhost:8000
- **Production**: ⏳ Ready for deployment

## Deployment Options

### 1. 🌐 Cloud Deployment (Recommended for Mobile Use)

#### Option A: Railway (Easiest)
1. **Create Railway Account**: Go to [railway.app](https://railway.app)
2. **Connect GitHub**: Link your GitHub account
3. **Deploy from GitHub**: 
   ```bash
   # Push your code to GitHub first
   git add .
   git commit -m "Prepare for deployment"
   git push origin main
   ```
4. **Select Repository**: Choose your spam detection repo
5. **Configure**: Railway will auto-detect Python and deploy
6. **Get URL**: You'll get a URL like `https://your-app-name.railway.app`

#### Option B: Heroku
1. **Install Heroku CLI**
2. **Create Heroku App**:
   ```bash
   cd /Users/shreyasgowda/Documents/Spam_Detection/ml-backend
   heroku create your-app-name
   git push heroku main
   ```

### 2. 🏠 Local Network Deployment

#### Current Setup (Development Only)
- **Emulator**: `http://10.0.2.2:8000` ✅ Working
- **Real Phone**: Need your computer's IP address

#### For Real Phone Testing
1. **Find Your IP**:
   ```bash
   ifconfig | grep "inet " | grep -v 127.0.0.1
   ```
2. **Update Android Config**:
   - Change `CURRENT_ENVIRONMENT` in `ApiConfig.kt` to `Environment.LOCAL_DEVICE`
   - Update `LOCAL_DEVICE_URL` with your actual IP
3. **Start Backend**:
   ```bash
   cd /Users/shreyasgowda/Documents/Spam_Detection/ml-backend
   /Users/shreyasgowda/Documents/Spam_Detection/ml-backend/sms_env/bin/python main.py
   ```

## 🔧 Android Configuration

### Switch Between Environments
Edit `app/src/main/kotlin/com/smsecurity/app/config/ApiConfig.kt`:

```kotlin
// For local emulator testing
const val CURRENT_ENVIRONMENT = Environment.LOCAL_EMULATOR

// For real phone on same network
const val CURRENT_ENVIRONMENT = Environment.LOCAL_DEVICE

// For production deployment
const val CURRENT_ENVIRONMENT = Environment.PRODUCTION
```

### Production Setup
1. **Deploy Backend** to Railway/Heroku
2. **Update Production URL** in `ApiConfig.kt`:
   ```kotlin
   private const val PRODUCTION_URL = "https://your-actual-url.railway.app/"
   ```
3. **Change Environment**:
   ```kotlin
   const val CURRENT_ENVIRONMENT = Environment.PRODUCTION
   ```
4. **Rebuild App**:
   ```bash
   cd /Users/shreyasgowda/Documents/Spam_Detection/android-app
   ./gradlew assembleRelease
   ```

## 🔒 Security Considerations

### For Production Deployment
- [ ] Add API authentication
- [ ] Implement rate limiting
- [ ] Use HTTPS only
- [ ] Add environment variables for secrets
- [ ] Enable CORS properly
- [ ] Add monitoring and logging

### Current Security Status
- ✅ HTTPS ready
- ✅ CORS enabled
- ⚠️ No authentication (add for production)
- ⚠️ No rate limiting (add for production)

## 📱 Usage Scenarios

| Scenario | Backend Location | Works When |
|----------|------------------|------------|
| **Development** | Localhost | Computer + emulator running |
| **Home Testing** | Local Network | Phone on same WiFi |
| **Mobile Production** | Cloud (Railway/Heroku) | Anywhere with internet |
| **Offline Mode** | Built-in rules | Always (limited functionality) |

## 🚀 Quick Production Deploy

### Railway (5 minutes)
1. Push code to GitHub
2. Connect Railway to GitHub
3. Deploy automatically
4. Update Android app URL
5. Rebuild and test

### Benefits of Cloud Deployment
- ✅ Works anywhere
- ✅ 24/7 availability
- ✅ Professional solution
- ✅ Handles multiple users
- ✅ Automatic scaling

## 📝 Next Steps

1. **Test Current Setup**: Verify local functionality
2. **Choose Deployment**: Railway recommended for beginners
3. **Deploy Backend**: Follow Railway setup
4. **Update Android**: Change environment config
5. **Test Mobile**: Install on real device and test