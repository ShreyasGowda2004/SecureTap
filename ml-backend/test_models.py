#!/usr/bin/env python3
"""
Simple test to check if models work correctly
"""
import sys
import os
sys.path.append('/Users/shreyasgowda/Documents/Spam_Detection/ml-backend')

from models.url_analyzer import URLAnalyzer

def test_models():
    print("🧪 Testing ML Models...")
    
    # Initialize analyzer
    analyzer = URLAnalyzer()
    
    # Load models
    print("📥 Loading models...")
    try:
        analyzer.load_models()
        print("✅ Models loaded successfully")
    except Exception as e:
        print(f"❌ Failed to load models: {e}")
        return False
    
    # Test URLs
    test_cases = [
        {
            "url": "https://google.com",
            "sms": "Check this out",
            "expected": "safe"
        },
        {
            "url": "https://malicious-site.com/claim?id=123", 
            "sms": "Click here to claim your prize",
            "expected": "malicious"
        },
        {
            "url": "https://secure-bank-verify.net/emergency",
            "sms": "URGENT: Your account has been compromised!",
            "expected": "malicious"
        },
        {
            "url": "https://fake-bank.com/login",
            "sms": "Your account balance is low. Visit immediately!",
            "expected": "malicious"
        }
    ]
    
    print("\n🔍 Testing URL Analysis...")
    for i, test in enumerate(test_cases, 1):
        print(f"\n--- Test {i} ---")
        print(f"URL: {test['url']}")
        print(f"SMS: {test['sms']}")
        print(f"Expected: {test['expected']}")
        
        try:
            result = analyzer.analyze_url(test['url'], test['sms'])
            is_malicious = result.get('is_malicious', False)
            confidence = result.get('confidence', 0)
            risk_factors = result.get('risk_factors', [])
            
            print(f"Result: {'🚨 MALICIOUS' if is_malicious else '✅ SAFE'}")
            print(f"Confidence: {confidence:.2f}")
            print(f"Risk factors: {risk_factors}")
            
            # Check if result matches expectation
            expected_malicious = test['expected'] == 'malicious'
            if is_malicious == expected_malicious:
                print("✅ CORRECT")
            else:
                print("❌ INCORRECT")
                
        except Exception as e:
            print(f"❌ Analysis failed: {e}")
            import traceback
            traceback.print_exc()
    
    return True

if __name__ == "__main__":
    if test_models():
        print("\n🎯 Model testing completed!")
    else:
        print("\n❌ Model testing failed!")