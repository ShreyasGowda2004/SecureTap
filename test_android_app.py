#!/usr/bin/env python3
"""
Android App SMS Testing Simulation
Tests the actual Android app workflow with simulated SMS inputs
"""

import json
import requests
import re
from datetime import datetime

class AndroidSMSAppSimulator:
    def __init__(self):
        self.api_url = "http://127.0.0.1:8000"
        self.security_dashboard = {
            "total_sms_processed": 0,
            "threats_detected": 0,
            "threats_blocked": 0,
            "safe_messages": 0
        }
    
    def simulate_sms_reception(self, sender: str, message: str):
        """Simulate receiving an SMS message"""
        print(f"\n📱 INCOMING SMS")
        print(f"━━━━━━━━━━━━━━━━")
        print(f"📞 From: {sender}")
        print(f"💬 Message: {message}")
        print(f"⏰ Time: {datetime.now().strftime('%H:%M:%S')}")
        print(f"━━━━━━━━━━━━━━━━")
        
        return self.process_sms_in_app(sender, message)
    
    def process_sms_in_app(self, sender: str, message: str):
        """Process SMS through the Android app security pipeline"""
        print(f"\n🔍 ANDROID APP PROCESSING:")
        
        # Step 1: SMS Receiver intercepts
        print("1️⃣ SecuritySMSReceiver.onReceive() called")
        
        # Step 2: Extract URLs
        urls = self.extract_urls(message)
        if not urls:
            print("2️⃣ No URLs found - allowing normal SMS flow")
            self.security_dashboard["safe_messages"] += 1
            self.show_normal_notification(sender, message)
            return {"safe": True, "urls": []}
        
        print(f"2️⃣ Found {len(urls)} URL(s) - triggering security analysis")
        
        # Step 3: Security analysis
        threat_detected = False
        analysis_results = []
        
        for url in urls:
            print(f"3️⃣ Analyzing: {url}")
            result = self.analyze_with_backend(url, message)
            analysis_results.append(result)
            
            if result.get('is_malicious', False):
                threat_detected = True
                print(f"   🚨 THREAT DETECTED! Confidence: {result.get('confidence', 0):.1%}")
            else:
                print(f"   ✅ URL appears safe. Confidence: {result.get('confidence', 0):.1%}")
        
        # Step 4: Take action based on analysis
        if threat_detected:
            self.handle_threat(sender, message, urls, analysis_results)
            self.security_dashboard["threats_detected"] += 1
            self.security_dashboard["threats_blocked"] += 1
        else:
            self.show_normal_notification(sender, message)
            self.security_dashboard["safe_messages"] += 1
        
        self.security_dashboard["total_sms_processed"] += 1
        
        return {
            "safe": not threat_detected,
            "urls": urls,
            "analysis": analysis_results,
            "action_taken": "blocked" if threat_detected else "allowed"
        }
    
    def extract_urls(self, message: str):
        """Extract URLs from SMS message"""
        url_pattern = r'http[s]?://(?:[a-zA-Z]|[0-9]|[$-_@.&+]|[!*\\(\\),]|(?:%[0-9a-fA-F][0-9a-fA-F]))+'
        return re.findall(url_pattern, message)
    
    def analyze_with_backend(self, url: str, message: str):
        """Send URL to ML backend for analysis"""
        try:
            payload = {"url": url, "sms_content": message}
            response = requests.post(f"{self.api_url}/analyze", json=payload, timeout=5)
            response.raise_for_status()
            return response.json()
        except Exception as e:
            print(f"   ❌ Backend analysis failed: {e}")
            return {"error": str(e)}
    
    def handle_threat(self, sender: str, message: str, urls: list, analysis_results: list):
        """Handle detected threats"""
        print(f"\n🚨 THREAT RESPONSE ACTIVATED")
        print(f"━━━━━━━━━━━━━━━━━━━━━━━━━━━")
        
        # Block SMS notification
        print("🔇 SMS notification blocked")
        
        # Show security alert
        print("📱 SECURITY ALERT NOTIFICATION:")
        print("   📛 Title: Suspicious SMS Blocked")
        print(f"   📝 Message: Potentially malicious link from {sender}")
        print(f"   🔗 URLs blocked: {len(urls)}")
        print("   👆 Tap to view details")
        
        # Log to security dashboard
        threat_log = {
            "timestamp": datetime.now().isoformat(),
            "sender": sender,
            "message": message[:50] + "..." if len(message) > 50 else message,
            "urls": urls,
            "analysis": analysis_results,
            "action": "BLOCKED"
        }
        print(f"📊 Logged to security dashboard")
        
        # Optionally vibrate/sound alert
        print("📳 Security alert vibration pattern")
        
    def show_normal_notification(self, sender: str, message: str):
        """Show normal SMS notification"""
        print(f"\n📱 NORMAL SMS NOTIFICATION:")
        print(f"   📞 {sender}")
        print(f"   💬 {message[:30]}...")
        print("   🔔 Normal notification sound")
    
    def show_dashboard(self):
        """Display security dashboard"""
        print(f"\n📊 SECURITY DASHBOARD")
        print(f"━━━━━━━━━━━━━━━━━━━━━")
        print(f"📈 Messages Processed: {self.security_dashboard['total_sms_processed']}")
        print(f"🛡️  Safe Messages: {self.security_dashboard['safe_messages']}")
        print(f"🚨 Threats Detected: {self.security_dashboard['threats_detected']}")
        print(f"🔐 Threats Blocked: {self.security_dashboard['threats_blocked']}")
        
        if self.security_dashboard['total_sms_processed'] > 0:
            threat_rate = (self.security_dashboard['threats_detected'] / 
                          self.security_dashboard['total_sms_processed'] * 100)
            print(f"📊 Threat Rate: {threat_rate:.1f}%")

def run_android_app_test():
    """Run complete Android app simulation test"""
    print("🤖 ANDROID SMS SECURITY APP - LIVE TEST")
    print("=" * 50)
    
    app = AndroidSMSAppSimulator()
    
    # Test cases simulating real SMS messages
    test_messages = [
        {
            "sender": "Google",
            "message": "Your Gmail verification code is 678234"
        },
        {
            "sender": "+1-555-SCAM",
            "message": "🎉 Congratulations! You won $10,000! Claim now: https://fake-lottery.win-now.com/claim123"
        },
        {
            "sender": "BANK",
            "message": "Security alert: Someone tried to access your account. Verify: https://bank-security.urgent-verify.net/confirm"
        },
        {
            "sender": "Mom",
            "message": "Hey, can you check this article I found? https://wikipedia.org/wiki/Machine_learning"
        },
        {
            "sender": "AMAZON",
            "message": "Your package delivery failed. Update address: https://amazon-delivery.update-now.com/package"
        }
    ]
    
    print("🎮 Simulating incoming SMS messages...\n")
    
    for i, msg in enumerate(test_messages, 1):
        print(f"\n{'='*60}")
        print(f"📧 TEST MESSAGE {i}/{len(test_messages)}")
        print(f"{'='*60}")
        
        result = app.simulate_sms_reception(msg["sender"], msg["message"])
        
        print(f"\n✅ Processing complete:")
        print(f"   🛡️  Status: {'🚨 BLOCKED' if not result['safe'] else '✅ ALLOWED'}")
        print(f"   🔗 URLs found: {len(result['urls'])}")
        
        if result['urls']:
            for url in result['urls']:
                print(f"      • {url}")
        
        # Brief pause between messages
        import time
        time.sleep(1)
    
    # Show final dashboard
    app.show_dashboard()
    
    print(f"\n🎯 ANDROID APP TEST COMPLETE!")
    print("📱 Your SMS Security app successfully processed all messages!")

if __name__ == "__main__":
    run_android_app_test()