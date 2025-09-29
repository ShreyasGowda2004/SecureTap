import pytest
import httpx
from fastapi.testclient import TestClient
from main import app

client = TestClient(app)

def test_health_endpoint():
    """Test health check endpoint"""
    response = client.get("/health")
    assert response.status_code == 200
    data = response.json()
    assert "status" in data
    assert data["status"] == "healthy"

def test_analyze_url_endpoint():
    """Test URL analysis endpoint"""
    test_data = {
        "url": "https://secure-bank-update.tk/login",
        "sms_content": "Urgent: Your account will be suspended. Click here to verify: https://secure-bank-update.tk/login",
        "sender_info": "+1234567890"
    }
    
    response = client.post("/analyze", json=test_data)
    assert response.status_code == 200
    
    data = response.json()
    assert "url" in data
    assert "risk_level" in data
    assert "confidence" in data
    assert "supervised_score" in data
    assert "anomaly_score" in data
    assert data["risk_level"] in ["Safe", "Suspicious", "Phishing"]

def test_analyze_safe_url():
    """Test analysis of a safe URL"""
    test_data = {
        "url": "https://google.com/search",
        "sms_content": "Check out this search result: https://google.com/search",
        "sender_info": "Friend"
    }
    
    response = client.post("/analyze", json=test_data)
    assert response.status_code == 200
    
    data = response.json()
    # Should be classified as safe or at least not phishing
    assert data["risk_level"] in ["Safe", "Suspicious"]

def test_feedback_endpoint():
    """Test feedback submission endpoint"""
    feedback_data = {
        "url": "https://example.com",
        "predicted_label": "Safe",
        "actual_label": "Phishing",
        "user_id": "test_user",
        "additional_info": "This was actually a phishing attempt"
    }
    
    response = client.post("/feedback", json=feedback_data)
    assert response.status_code == 200
    
    data = response.json()
    assert "message" in data
    assert "feedback_id" in data

def test_model_status_endpoint():
    """Test model status endpoint"""
    response = client.get("/models/status")
    assert response.status_code == 200
    
    data = response.json()
    assert "models_loaded" in data

def test_invalid_url_analysis():
    """Test analysis with invalid data"""
    test_data = {
        "url": "",  # Empty URL
        "sms_content": "Invalid test",
        "sender_info": ""
    }
    
    response = client.post("/analyze", json=test_data)
    # Should handle gracefully, either return error or default response
    assert response.status_code in [200, 400, 422]

if __name__ == "__main__":
    pytest.main([__file__])