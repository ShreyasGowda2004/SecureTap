#!/usr/bin/env python3
"""
Simple test of the trained models
"""

import sys
import os

# Add current directory to path
sys.path.insert(0, os.path.dirname(__file__))

# Import the detector
from train_advanced_models import AdvancedURLDetector

def main():
    print("🧪 Testing Advanced Models\n")
    print("=" * 60)
    
    # Initialize detector
    detector = AdvancedURLDetector()
    
    # Load the trained models
    detector.load_models()
    
    print("\n📊 Running Test Cases:\n")
    
    # Test cases
    test_urls = [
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
    
    correct = 0
    total = len(test_urls)
    
    for i, (url, expected) in enumerate(test_urls, 1):
        result = detector.predict(url)
        prediction = "MALICIOUS" if result['is_phishing'] else "SAFE"
        confidence = result['confidence']
        
        is_correct = prediction == expected
        correct += is_correct
        
        status = "✅" if is_correct else "❌"
        emoji = "🚨" if prediction == "MALICIOUS" else "✅"
        
        print(f"{status} Test {i}/{total}: {emoji} {prediction} | {confidence:.1f}% | {url}")
    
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
    success = main()
    sys.exit(0 if success else 1)
