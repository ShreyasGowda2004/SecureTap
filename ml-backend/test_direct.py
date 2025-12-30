#!/usr/bin/env python3
"""
Direct test of the trained v2 models
"""

import joblib
import numpy as np
import re
from urllib.parse import urlparse

def extract_url_features(url):
    """Extract features from URL"""
    parsed = urlparse(url)
    domain = parsed.netloc
    path = parsed.path
    
    features = {
        'url_length': len(url),
        'domain_length': len(domain),
        'path_length': len(path),
        'num_dots': url.count('.'),
        'num_hyphens': url.count('-'),
        'num_digits': sum(c.isdigit() for c in url),
        'has_ip': bool(re.search(r'\d+\.\d+\.\d+\.\d+', domain)),
        'has_https': 1 if parsed.scheme == 'https' else 0,
        'suspicious_tld': 1 if any(tld in domain for tld in ['.tk', '.ml', '.ga', '.cf', '.gq', '.xyz', '.info', '.top']) else 0,
        'num_subdomains': domain.count('.') - 1 if domain else 0,
    }
    
    # Convert to list in consistent order
    return [
        features['url_length'],
        features['domain_length'],
        features['path_length'],
        features['num_dots'],
        features['num_hyphens'],
        features['num_digits'],
        features['has_ip'],
        features['has_https'],
        features['suspicious_tld'],
        features['num_subdomains']
    ]

def main():
    print("🧪 Testing Trained V2 Models\n")
    print("=" * 60)
    
    # Load models
    try:
        print("📂 Loading models...")
        supervised_model = joblib.load('models/trained/supervised_model_v2.joblib')
        scaler = joblib.load('models/trained/feature_scaler_v2.joblib')
        print("✅ Models loaded!\n")
    except Exception as e:
        print(f"❌ Error loading models: {e}")
        return False
    
    # Test URLs
    test_cases = [
        ("https://www.apple.com/support", "SAFE"),
        ("https://www.amazon.com/account", "SAFE"),
        ("http://urgent-apple-verify.com/suspended", "MALICIOUS"),
        ("http://paypa1-alert.net/account", "MALICIOUS"),
        ("https://www.google.com/search", "SAFE"),
        ("http://fake-banking-security.com/urgent", "MALICIOUS"),
        ("https://www.netflix.com/browse", "SAFE"),
        ("http://amaz0n-winner.com/prize", "MALICIOUS"),
        ("https://github.com/python", "SAFE"),
        ("http://secure-verify-account.tk/login", "MALICIOUS")
    ]
    
    print("📊 Running Tests:\n")
    
    correct = 0
    total = len(test_cases)
    
    for i, (url, expected) in enumerate(test_cases, 1):
        # Extract features
        features = extract_url_features(url)
        features_scaled = scaler.transform([features])
        
        # Predict
        prediction = supervised_model.predict(features_scaled)[0]
        proba = supervised_model.predict_proba(features_scaled)[0]
        confidence = max(proba) * 100
        
        result = "MALICIOUS" if prediction == 1 else "SAFE"
        is_correct = result == expected
        correct += is_correct
        
        status = "✅" if is_correct else "❌"
        emoji = "🚨" if result == "MALICIOUS" else "✅"
        
        print(f"{status} Test {i}/{total}: {emoji} {result} | {confidence:.1f}% | {url}")
    
    # Summary
    accuracy = (correct / total) * 100
    print("\n" + "=" * 60)
    print(f"🎯 Accuracy: {correct}/{total} ({accuracy:.1f}%)")
    
    if accuracy >= 80:
        print("✅ Models working correctly!")
        return True
    else:
        print("⚠️  Models need improvement")
        return False

if __name__ == "__main__":
    import sys
    success = main()
    sys.exit(0 if success else 1)
