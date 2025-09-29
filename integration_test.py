#!/usr/bin/env python3
"""
End-to-End Integration Test
Tests the complete SMS security system from SMS reception to threat detection
"""

import requests
import json
import subprocess
import time
import os

def check_ml_backend():
    """Check if ML backend is running and responsive"""
    print("🔌 Checking ML Backend...")
    try:
        response = requests.get("http://127.0.0.1:8000/health", timeout=5)
        if response.status_code == 200:
            health = response.json()
            print(f"✅ ML Backend: Online")
            print(f"📊 Models loaded: {health.get('models', {}).get('models_loaded', False)}")
            return True
        else:
            print(f"❌ ML Backend: HTTP {response.status_code}")
            return False
    except Exception as e:
        print(f"❌ ML Backend: {e}")
        return False

def check_android_apk():
    """Check if Android APK is built and ready"""
    print("\n📱 Checking Android APK...")
    apk_path = "/Users/shreyasgowda/Documents/Spam_Detection/android-app/app/build/outputs/apk/debug/app-debug.apk"
    
    if os.path.exists(apk_path):
        size = os.path.getsize(apk_path)
        print(f"✅ Android APK: Built ({size // 1024} KB)")
        return True
    else:
        print(f"❌ Android APK: Not found")
        return False

def test_threat_detection():
    """Test the threat detection with various scenarios"""
    print("\n🔍 Testing Threat Detection...")
    
    test_cases = [
        {
            "name": "Malicious - Prize Scam",
            "url": "https://malicious-site.com/claim?id=123",
            "sms": "🎉 Congratulations! You won $10,000! Claim now",
            "expected": True
        },
        {
            "name": "Malicious - Banking Phish", 
            "url": "https://fake-bank.com/login",
            "sms": "Your account balance is low. Visit immediately!",
            "expected": True
        },
        {
            "name": "Safe - Wikipedia",
            "url": "https://wikipedia.org/wiki/Machine_learning", 
            "sms": "Check out this article",
            "expected": False
        },
        {
            "name": "Malicious - URL Shortener",
            "url": "http://bit.ly/evil123",
            "sms": "URGENT!!! Click NOW or LOSE ACCESS FOREVER!",
            "expected": True
        }
    ]
    
    results = []
    for test in test_cases:
        print(f"\n  🧪 {test['name']}")
        print(f"     URL: {test['url']}")
        print(f"     SMS: {test['sms']}")
        
        try:
            payload = {
                "url": test['url'],
                "sms_content": test['sms']
            }
            
            response = requests.post(
                "http://127.0.0.1:8000/analyze",
                json=payload,
                timeout=10
            )
            
            if response.status_code == 200:
                result = response.json()
                is_malicious = result.get('is_malicious', False)
                confidence = result.get('confidence', 0)
                risk_factors = result.get('risk_factors', [])
                
                status = "🚨 THREAT" if is_malicious else "✅ SAFE"
                correct = "✅" if (is_malicious == test['expected']) else "❌"
                
                print(f"     Result: {status} ({confidence:.1%}) {correct}")
                if risk_factors:
                    print(f"     Risks: {', '.join(risk_factors)}")
                
                results.append({
                    'test': test['name'],
                    'correct': is_malicious == test['expected'],
                    'confidence': confidence
                })
            else:
                print(f"     ❌ API Error: {response.status_code}")
                results.append({
                    'test': test['name'], 
                    'correct': False,
                    'confidence': 0
                })
                
        except Exception as e:
            print(f"     ❌ Request failed: {e}")
            results.append({
                'test': test['name'],
                'correct': False, 
                'confidence': 0
            })
    
    return results

def check_mobile_preview():
    """Check if mobile preview is accessible"""
    print("\n📱 Checking Mobile Preview...")
    try:
        # Check if mobile preview HTML exists
        preview_path = "/Users/shreyasgowda/Documents/Spam_Detection/mobile-preview.html"
        if os.path.exists(preview_path):
            print("✅ Mobile Preview: HTML file exists")
            
            # Try to access if server is running
            try:
                response = requests.get("http://localhost:3000", timeout=2)
                if response.status_code == 200:
                    print("✅ Mobile Preview: Server running on port 3000")
                    return True
                else:
                    print("⚠️  Mobile Preview: HTML exists but server not running")
                    return True
            except:
                print("⚠️  Mobile Preview: HTML exists but server not running")
                return True
        else:
            print("❌ Mobile Preview: HTML file not found")
            return False
    except Exception as e:
        print(f"❌ Mobile Preview: {e}")
        return False

def run_integration_test():
    """Run complete integration test"""
    print("🚀 SMS SECURITY SYSTEM - INTEGRATION TEST")
    print("=" * 55)
    
    # Component checks
    ml_ok = check_ml_backend()
    apk_ok = check_android_apk()
    preview_ok = check_mobile_preview()
    
    if not ml_ok:
        print("\n❌ Cannot continue - ML Backend not running")
        print("💡 Start with: python /path/to/ml-backend/main.py")
        return False
    
    # Threat detection tests
    results = test_threat_detection()
    
    # Calculate accuracy
    correct_count = sum(1 for r in results if r['correct'])
    total_count = len(results)
    accuracy = (correct_count / total_count) * 100 if total_count > 0 else 0
    
    # Summary
    print(f"\n📊 INTEGRATION TEST SUMMARY")
    print("=" * 35)
    print(f"🧠 ML Backend: {'✅ Online' if ml_ok else '❌ Offline'}")
    print(f"📱 Android APK: {'✅ Built' if apk_ok else '❌ Missing'}")
    print(f"📱 Mobile Preview: {'✅ Available' if preview_ok else '❌ Missing'}")
    print(f"🎯 Threat Detection: {correct_count}/{total_count} ({accuracy:.1f}%)")
    
    if accuracy >= 75 and ml_ok and apk_ok:
        print(f"\n🎉 INTEGRATION TEST PASSED!")
        print("✅ SMS Security System is ready for deployment!")
        return True
    else:
        print(f"\n⚠️  INTEGRATION TEST ISSUES FOUND")
        if accuracy < 75:
            print(f"   📉 Threat detection accuracy too low: {accuracy:.1f}%")
        if not apk_ok:
            print(f"   📱 Android APK needs to be built")
        return False

if __name__ == "__main__":
    success = run_integration_test()
    exit(0 if success else 1)