#!/usr/bin/env python3
"""
Complete SMS Detection Flow Test
Simulates the Android app's SMS processing pipeline
"""

import requests
import json
import re
import time
from datetime import datetime
from typing import List, Dict, Any

class SMSDetectionTester:
    def __init__(self, api_base_url: str = "http://127.0.0.1:8000"):
        self.api_base_url = api_base_url
        self.test_messages = [
            {
                "sender": "+1234567890",
                "message": "Click here to claim your prize: https://malicious-site.com/claim?id=123",
                "timestamp": datetime.now().isoformat(),
                "expected_threat": True
            },
            {
                "sender": "BANK-ALERT",
                "message": "Your account balance is low. Visit https://fake-bank.com/login to add funds immediately!",
                "timestamp": datetime.now().isoformat(),
                "expected_threat": True
            },
            {
                "sender": "+9876543210",
                "message": "Hey, check out this article: https://wikipedia.org/wiki/Machine_learning",
                "timestamp": datetime.now().isoformat(),
                "expected_threat": False
            },
            {
                "sender": "GOOGLE",
                "message": "Your verification code is 123456. Valid for 5 minutes.",
                "timestamp": datetime.now().isoformat(),
                "expected_threat": False
            },
            {
                "sender": "+1111111111",
                "message": "URGENT! Your account will be closed. Click: https://phishing-bank.net/urgent-action",
                "timestamp": datetime.now().isoformat(),
                "expected_threat": True
            }
        ]
    
    def extract_urls_from_sms(self, message: str) -> List[str]:
        """Extract URLs from SMS message (simulates Android app logic)"""
        url_pattern = r'http[s]?://(?:[a-zA-Z]|[0-9]|[$-_@.&+]|[!*\\(\\),]|(?:%[0-9a-fA-F][0-9a-fA-F]))+'
        urls = re.findall(url_pattern, message)
        return urls
    
    def check_api_health(self) -> bool:
        """Check if ML backend API is running"""
        try:
            response = requests.get(f"{self.api_base_url}/health", timeout=5)
            return response.status_code == 200
        except requests.exceptions.RequestException:
            return False
    
    def analyze_url(self, url: str, sms_content: str) -> Dict[str, Any]:
        """Send URL to ML backend for analysis"""
        try:
            payload = {
                "url": url,
                "sms_content": sms_content
            }
            response = requests.post(
                f"{self.api_base_url}/analyze",
                json=payload,
                timeout=10
            )
            response.raise_for_status()
            return response.json()
        except requests.exceptions.RequestException as e:
            return {"error": str(e)}
    
    def process_sms(self, sms_data: Dict[str, Any]) -> Dict[str, Any]:
        """Complete SMS processing pipeline"""
        print(f"\n📱 Processing SMS from {sms_data['sender']}")
        print(f"📄 Message: {sms_data['message']}")
        print(f"⏰ Received: {sms_data['timestamp']}")
        
        # Step 1: Extract URLs
        urls = self.extract_urls_from_sms(sms_data['message'])
        
        if not urls:
            print("✅ No URLs found in message - Safe")
            return {
                "sender": sms_data['sender'],
                "message": sms_data['message'],
                "urls_found": [],
                "threat_detected": False,
                "analysis_results": []
            }
        
        print(f"🔍 Found {len(urls)} URL(s): {urls}")
        
        # Step 2: Analyze each URL
        analysis_results = []
        overall_threat = False
        
        for url in urls:
            print(f"\n🔎 Analyzing URL: {url}")
            result = self.analyze_url(url, sms_data['message'])
            
            if "error" in result:
                print(f"❌ Analysis failed: {result['error']}")
                analysis_results.append({
                    "url": url,
                    "error": result['error']
                })
                continue
            
            # Parse ML backend response
            is_malicious = result.get('is_malicious', False)
            confidence = result.get('confidence', 0)
            risk_factors = result.get('risk_factors', [])
            
            analysis_results.append({
                "url": url,
                "is_malicious": is_malicious,
                "confidence": confidence,
                "risk_factors": risk_factors
            })
            
            if is_malicious:
                overall_threat = True
                print(f"🚨 THREAT DETECTED! Confidence: {confidence:.2%}")
                print(f"⚠️  Risk factors: {', '.join(risk_factors)}")
            else:
                print(f"✅ URL appears safe. Confidence: {confidence:.2%}")
        
        return {
            "sender": sms_data['sender'],
            "message": sms_data['message'],
            "urls_found": urls,
            "threat_detected": overall_threat,
            "analysis_results": analysis_results
        }
    
    def simulate_android_notification(self, result: Dict[str, Any]):
        """Simulate Android app notification behavior"""
        if result['threat_detected']:
            print(f"\n🔔 SECURITY NOTIFICATION:")
            print(f"📱 Suspicious SMS detected from {result['sender']}")
            print(f"⚠️  Potentially malicious URLs found")
            print(f"🛡️  Message blocked for your protection")
        else:
            print(f"\n✅ SMS from {result['sender']} appears safe")
    
    def run_comprehensive_test(self):
        """Run complete SMS detection test suite"""
        print("🚀 Starting SMS Detection Flow Test")
        print("=" * 50)
        
        # Check API health
        print("🔌 Checking ML Backend API...")
        if not self.check_api_health():
            print("❌ ML Backend API is not responding!")
            print("Please ensure the backend is running: python ml-backend/main.py")
            return False
        
        print("✅ ML Backend API is healthy")
        
        # Test each SMS message
        test_results = []
        correct_predictions = 0
        
        for i, sms_data in enumerate(self.test_messages, 1):
            print(f"\n{'='*60}")
            print(f"🧪 TEST CASE {i}/{len(self.test_messages)}")
            print(f"{'='*60}")
            
            # Process SMS
            result = self.process_sms(sms_data)
            
            # Simulate Android notification
            self.simulate_android_notification(result)
            
            # Check prediction accuracy
            predicted_threat = result['threat_detected']
            expected_threat = sms_data['expected_threat']
            
            is_correct = predicted_threat == expected_threat
            if is_correct:
                correct_predictions += 1
                print(f"✅ Prediction CORRECT: Expected {expected_threat}, Got {predicted_threat}")
            else:
                print(f"❌ Prediction INCORRECT: Expected {expected_threat}, Got {predicted_threat}")
            
            test_results.append({
                "test_case": i,
                "sms_data": sms_data,
                "result": result,
                "correct_prediction": is_correct
            })
            
            time.sleep(1)  # Brief pause between tests
        
        # Summary
        print(f"\n{'='*60}")
        print(f"📊 TEST SUMMARY")
        print(f"{'='*60}")
        
        accuracy = (correct_predictions / len(self.test_messages)) * 100
        print(f"🎯 Accuracy: {correct_predictions}/{len(self.test_messages)} ({accuracy:.1f}%)")
        
        # Detailed results
        print(f"\n📈 DETAILED RESULTS:")
        for result in test_results:
            status = "✅" if result['correct_prediction'] else "❌"
            threat_status = "🚨 THREAT" if result['result']['threat_detected'] else "✅ SAFE"
            print(f"{status} Test {result['test_case']}: {threat_status} - {result['sms_data']['sender']}")
        
        print(f"\n🏁 SMS Detection Flow Test Complete!")
        return accuracy >= 80  # Consider 80% accuracy as success


if __name__ == "__main__":
    tester = SMSDetectionTester()
    success = tester.run_comprehensive_test()
    
    if success:
        print(f"\n🎉 SMS Detection System is working correctly!")
    else:
        print(f"\n⚠️  SMS Detection System needs improvement.")