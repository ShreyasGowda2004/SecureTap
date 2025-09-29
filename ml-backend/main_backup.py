from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, HttpUrl
import joblib
import numpy as np
from typing import Dict, Any
import logging
from datetime import datetime
import json
import os
from contextlib import asynccontextmanager
from models.url_analyzer import URLAnalyzer
from models.feedback_handler import FeedbackHandler

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# Initialize components
url_analyzer = URLAnalyzer()
feedback_handler = FeedbackHandler()

@asynccontextmanager
async def lifespan(app: FastAPI):
    """Initialize models on startup"""
    try:
        url_analyzer.load_models()
        logger.info("Models loaded successfully")
    except Exception as e:
        logger.error(f"Failed to load models: {e}")
        raise
    yield
    # Cleanup if needed

app = FastAPI(
    title="SMS URL Security API",
    description="ML-powered URL security analysis for SMS content",
    version="1.0.0",
    lifespan=lifespan
)

# CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],  # Configure appropriately for production
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

class URLAnalysisRequest(BaseModel):
    url: str
    sms_content: str = ""
    sender_info: str = ""

class FeedbackRequest(BaseModel):
    url: str
    predicted_label: str
    actual_label: str
    user_id: str = "anonymous"
    additional_info: str = ""

class URLAnalysisResponse(BaseModel):
    url: str
    is_malicious: bool
    confidence: float
    risk_factors: list
    supervised_score: float
    anomaly_score: float
    rule_based_score: float
    combined_score: float
    url_features: Dict[str, Any]
    timestamp: str

@app.get("/")
async def root():
    return {"message": "SMS URL Security API", "status": "running"}

@app.get("/health")
async def health_check():
    """Health check endpoint"""
    model_status = url_analyzer.get_model_status()
    return {
        "status": "healthy",
        "timestamp": datetime.now().isoformat(),
        "models": model_status
    }

@app.post("/analyze", response_model=URLAnalysisResponse)
async def analyze_url(request: URLAnalysisRequest):
    """Analyze URL for security threats"""
    try:
        result = url_analyzer.analyze_url(
            url=request.url,
            sms_content=request.sms_content,
            sender_info=request.sender_info
        )
        
        return URLAnalysisResponse(
            url=request.url,
            is_malicious=result["is_malicious"],
            confidence=result["confidence"],
            risk_factors=result["risk_factors"],
            supervised_score=result["supervised_score"],
            anomaly_score=result["anomaly_score"],
            rule_based_score=result["rule_based_score"],
            combined_score=result["combined_score"],
            url_features=result["url_features"],
            timestamp=datetime.now().isoformat()
        )
    
    except Exception as e:
        logger.error(f"Analysis failed for URL {request.url}: {e}")
        raise HTTPException(status_code=500, detail="Analysis failed")

@app.post("/feedback")
async def submit_feedback(request: FeedbackRequest):
    """Submit user feedback for model improvement"""
    try:
        feedback_id = feedback_handler.store_feedback(
            url=request.url,
            predicted_label=request.predicted_label,
            actual_label=request.actual_label,
            user_id=request.user_id,
            additional_info=request.additional_info
        )
        
        return {
            "message": "Feedback received",
            "feedback_id": feedback_id,
            "timestamp": datetime.now().isoformat()
        }
    
    except Exception as e:
        logger.error(f"Feedback submission failed: {e}")
        raise HTTPException(status_code=500, detail="Feedback submission failed")

@app.get("/models/status")
async def get_model_status():
    """Get model status and performance metrics"""
    try:
        status = url_analyzer.get_detailed_status()
        return status
    
    except Exception as e:
        logger.error(f"Failed to get model status: {e}")
        raise HTTPException(status_code=500, detail="Failed to get model status")

@app.get("/retrain")
async def retrain_models():
    """Trigger model retraining (admin endpoint)"""
    try:
        # This would typically be protected with authentication
        result = url_analyzer.retrain_models()
        return {
            "message": "Retraining initiated",
            "result": result,
            "timestamp": datetime.now().isoformat()
        }
    
    except Exception as e:
        logger.error(f"Retraining failed: {e}")
        raise HTTPException(status_code=500, detail="Retraining failed")

@app.get("/health")
async def health_check():
    """Health check endpoint for deployment services"""
    return {
        "status": "healthy",
        "timestamp": datetime.now().isoformat(),
        "service": "SecureTap ML Backend",
        "version": "1.0.0"
    }

if __name__ == "__main__":
    import uvicorn
    port = int(os.environ.get("PORT", 8000))
    uvicorn.run(app, host="0.0.0.0", port=port)