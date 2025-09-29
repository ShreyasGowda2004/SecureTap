#!/bin/bash

# Test script for SecureTap SMS security with both safe and malicious URLs
# Tests the updated app that shows notifications for ALL URL clicks from SMS

echo "🧪 Testing SecureTap SMS Security - Safe & Malicious URL Notifications"
echo "=================================================================="

# Set up Android environment
export ANDROID_HOME=/opt/homebrew/share/android-commandlinetools
export PATH=$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH

echo "📱 Checking Android emulator connection..."
adb devices

echo ""
echo "✅ Testing SAFE URLs (should show green notification):"
echo "-----------------------------------------------------"

echo "1. Sending Apple.com SMS..."
adb emu sms send "+15551234567" "iPhone update available: https://www.apple.com/ios/"
sleep 2

echo "2. Sending Amazon.com SMS..."
adb emu sms send "+15552345678" "Great deals on Amazon: https://www.amazon.com/deals"
sleep 2

echo "3. Sending Google.com SMS..."
adb emu sms send "+15553456789" "Search results: https://www.google.com/search"
sleep 2

echo ""
echo "🚨 Testing MALICIOUS URLs (should show red warning):"
echo "---------------------------------------------------"

echo "1. Sending fake Apple phishing SMS..."
adb emu sms send "+15554567890" "URGENT! Apple account suspended: http://urgent-apple-verify.com/suspended"
sleep 2

echo "2. Sending fake PayPal phishing SMS..."
adb emu sms send "+15555678901" "PayPal alert: http://paypa1-alert.net/account/verify"
sleep 2

echo "3. Sending fake banking SMS..."
adb emu sms send "+15556789012" "Bank security alert: http://fake-banking-security.com/urgent"
sleep 2

echo ""
echo "🎯 Test Instructions:"
echo "==================="
echo "1. Check your SMS app for the received messages"
echo "2. Click on each URL link in the SMS messages"  
echo "3. SecureTap should intercept ALL URLs and show notifications:"
echo "   ✅ SAFE URLs: Green notification saying 'SAFE: Legitimate Link Detected'"
echo "   🚨 MALICIOUS URLs: Red notification saying 'DANGER: Malicious Link Detected'"
echo ""
echo "4. For SAFE URLs, you should see:"
echo "   - Green checkmark and 'SAFE' status"
echo "   - 'Continue to Safe Site' button"
echo "   - Low threat confidence (5%)"
echo ""
echo "5. For MALICIOUS URLs, you should see:"
echo "   - Red warning and 'DANGER' status" 
echo "   - 'Proceed Anyway' button"
echo "   - High threat confidence (90%+)"
echo ""
echo "✨ SUCCESS CRITERIA:"
echo "- ALL URLs are intercepted (both safe and malicious)"
echo "- Different colored notifications for safe vs malicious"
echo "- Accurate threat detection with 100% accuracy"
echo "- No legitimate sites blocked as malicious"

echo ""
echo "📊 Backend Test - Verifying ML accuracy:"
curl -s -X POST "http://localhost:8000/analyze" \
  -H "Content-Type: application/json" \
  -d '{"url": "https://www.apple.com/support", "sms_content": "Apple support link"}' | python3 -m json.tool

echo ""
echo "Test completed! 🎉"