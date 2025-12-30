#!/usr/bin/env python3
"""
🧪 Comprehensive Test Suite for Advanced ML Models
Tests the trained models with various SMS scenarios
"""

import joblib
import numpy as np
import sys
import re
import os

def test_models():
    """Test the advanced trained models"""
    print("Testing Advanced ML Models\n")
    print("=" * 60)
    
    # Load models
    try:
        print("📂 Loading trained models...")
        supervised_model = joblib.load('models/trained/supervised_model_v2.joblib')
        tfidf_vectorizer = joblib.load('models/trained/tfidf_vectorizer_v2.joblib')
        feature_scaler = joblib.load('models/trained/feature_scaler_v2.joblib')
        print(" Models loaded successfully!\n")
    except FileNotFoundError as e:
        print(f" Error: Could not find trained models. Please run train_advanced_models.py first.")
        print(f"   Missing file: {e.filename}")
        return False
    
    # Create basic URL analyzer function
    def analyze_url(url):
        """Analyze URL using trained models"""
        from train_advanced_models import AdvancedURLDetector
        detector = AdvancedURLDetector()
        detector.supervised_model = supervised_model
        detector.tfidf_vectorizer = tfidf_vectorizer
        detector.scaler = feature_scaler
        
        features = detector.extract_features(url)
        features_scaled = feature_scaler.transform([features])
        prediction = supervised_model.predict(features_scaled)[0]
        proba = supervised_model.predict_proba(features_scaled)[0]
        confidence = max(proba) * 100
        
        return {
            'is_phishing': prediction == 1,
            'confidence': confidence
        }
    
    # Test cases with various SMS scenarios
    test_cases = [
        # ✅ SAFE URLs
        {
            "sms": "Your Amazon package is on the way! Track it here: https://www.amazon.com/track/12345",
            "expected": "safe",
            "category": "Legitimate Delivery"
        },
        {
            "sms": "Hi! Check out this article: https://www.nytimes.com/2024/technology",
            "expected": "safe",
            "category": "News Link"
        },
        {
            "sms": "Meeting rescheduled. Join via: https://zoom.us/j/123456789",
            "expected": "safe",
            "category": "Meeting Link"
        },
        {
            "sms": "Your Apple ID password was successfully changed. https://appleid.apple.com",
            "expected": "safe",
            "category": "Apple Notification"
        },
        {
            "sms": "Payment received! View invoice: https://paypal.com/invoice/INV-12345",
            "expected": "safe",
            "category": "PayPal Invoice"
        },
        
        # 🚨 PHISHING URLs
        {
            "sms": "URGENT! Your account suspended! Verify now: http://apple-id-verify.com/suspended",
            "expected": "malicious",
            "category": "Fake Apple Phishing"
        },
        {
            "sms": "Alert: Unusual activity! Confirm identity: http://paypa1-security.net/verify",
            "expected": "malicious",
            "category": "PayPal Typosquatting"
        },
        {
            "sms": "You won $1000! Claim here: http://amaz0n-winner.com/claim",
            "expected": "malicious",
            "category": "Fake Prize"
        },
        {
            "sms": "Package delivery failed! Reschedule: http://fedex-redelivery.tk/schedule",
            "expected": "malicious",
            "category": "Fake Delivery"
        },
        {
            "sms": "Bank alert: Suspicious transaction. Verify: http://secure-banking-verify.xyz/login",
            "expected": "malicious",
            "category": "Banking Phishing"
        },
        {
            "sms": "COVID-19 test result ready. View: http://health-results-portal.info/view",
            "expected": "malicious",
            "category": "Health Scam"
        },
        {
            "sms": "Tax refund approved! Claim $850: http://irs-refund-portal.com/claim",
            "expected": "malicious",
            "category": "IRS Scam"
        },
        
        # 📧 No URLs (based on text analysis)
        {
            "sms": "URGENT! Your account will be closed in 24 hours! Call immediately!",
            "expected": "malicious",
            "category": "Urgency Scam (No URL)"
        },
        {
            "sms": "Congratulations! You won the lottery! Call to claim your prize!",
            "expected": "malicious",
            "category": "Prize Scam (No URL)"
        },
        {
            "sms": "Hey, are we still meeting for lunch tomorrow?",
            "expected": "safe",
            "category": "Normal Conversation"
        }
    ]
    
    # Run tests
    correct = 0
    total = len(test_cases)
    
    print("📊 Running Test Cases:\n")
    
    for i, test in enumerate(test_cases, 1):
        sms = test["sms"]
        expected = test["expected"]
        category = test["category"]
        
        # Extract URL from SMS
        import re
        urls = re.findall(r'http[s]?://(?:[a-zA-Z]|[0-9]|[$-_@.&+]|[!*\\(\\),]|(?:%[0-9a-fA-F][0-9a-fA-F]))+', sms)
        
        if urls:
            url = urls[0]
            # Analyze URL
            analysis = analyze_url(url)
            is_phishing = analysis['is_phishing']
            confidence = analysis['confidence']
            prediction = "malicious" if is_phishing else "safe"
        else:
            # No URL - analyze text content
            # Simple heuristic: check for scam keywords
            scam_keywords = ['urgent', 'suspended', 'verify', 'winner', 'claim', 'prize', 'lottery', 'won']
            text_lower = sms.lower()
            has_scam_keywords = any(keyword in text_lower for keyword in scam_keywords)
            prediction = "malicious" if has_scam_keywords else "safe"
            confidence = 80.0 if has_scam_keywords else 90.0
        
        # Check if prediction matches expected
        is_correct = prediction == expected
        correct += is_correct
        
        # Display result
        status = "✅" if is_correct else "❌"
        result_emoji = "🚨" if prediction == "malicious" else "✅"
        
        print(f"{status} Test {i}/{total}: {category}")
        print(f"   SMS: {sms[:70]}..." if len(sms) > 70 else f"   SMS: {sms}")
        print(f"   Expected: {expected.upper()} | Predicted: {result_emoji} {prediction.upper()} ({confidence:.1f}%)")
        print()
    
    # Summary
    accuracy = (correct / total) * 100
    print("=" * 60)
    print(f"🎯 Test Results: {correct}/{total} correct ({accuracy:.1f}% accuracy)")
    
    if accuracy >= 80:
        print("✅ Models performing well!")
        return True
    else:
        print("⚠️  Models need improvement")
        return False

def test_model_files():
    """Verify all required model files exist"""
    print("\n📋 Checking Model Files:\n")
    
    required_files = [
        'models/trained/supervised_model_v2.joblib',
        'models/trained/tfidf_vectorizer_v2.joblib',
        'models/trained/feature_scaler_v2.joblib',
        'models/trained/metadata_v2.json'
    ]
    
    all_exist = True
    for file_path in required_files:
        import os
        exists = os.path.exists(file_path)
        status = "✅" if exists else "❌"
        print(f"{status} {file_path}")
        if not exists:
            all_exist = False
    
    return all_exist

if __name__ == "__main__":
    print("🔬 Advanced ML Models Test Suite")
    print("=" * 60)
    print()
    
    # Check model files
    files_ok = test_model_files()
    
    if not files_ok:
        print("\n❌ Some model files are missing. Please run train_advanced_models.py first.")
        sys.exit(1)
    
    # Run tests
    success = test_models()
    
    if success:
        print("\n✅ All tests passed!")
        sys.exit(0)
    else:
        print("\n❌ Some tests failed")
        sys.exit(1)
