#!/bin/bash
# Test SMS with production-ready integrated ML app

ADB=~/Library/Android/sdk/platform-tools/adb

echo "🧪 Testing SecureTap with Integrated ML"
echo "========================================"
echo ""

# Get emulator
EMULATOR=$($ADB devices | grep emulator | awk '{print $1}')

if [ -z "$EMULATOR" ]; then
    echo "❌ No emulator found"
    exit 1
fi

echo "📱 Using emulator: $EMULATOR"
echo ""

# Test cases
echo "📨 Sending test SMS messages..."
echo ""

# Test 1: Safe URL (Apple)
echo "✅ Test 1: Safe Apple URL"
$ADB -s $EMULATOR emu sms send +1234567890 "Your order is confirmed! Track it here: https://www.apple.com/support"
sleep 2

# Test 2: Safe URL (Amazon)
echo "✅ Test 2: Safe Amazon URL"
$ADB -s $EMULATOR emu sms send +1234567891 "Package arriving today: https://www.amazon.com/track/12345"
sleep 2

# Test 3: Phishing URL (Fake Apple)
echo "🚨 Test 3: Phishing - Fake Apple"
$ADB -s $EMULATOR emu sms send +1555000001 "URGENT! Your Apple ID suspended! Verify now: http://apple-id-verify.tk/suspended"
sleep 2

# Test 4: Phishing URL (PayPal typosquatting)
echo "🚨 Test 4: Phishing - PayPal Typosquatting"
$ADB -s $EMULATOR emu sms send +1555000002 "Alert: Unusual activity! Confirm: http://paypa1-security.net/verify"
sleep 2

# Test 5: Safe URL (Google)
echo "✅ Test 5: Safe Google URL"
$ADB -s $EMULATOR emu sms send +1234567892 "Meeting link: https://www.google.com/meet/abc-defg-hij"
sleep 2

# Test 6: Phishing URL (Prize scam)
echo "🚨 Test 6: Phishing - Prize Scam"
$ADB -s $EMULATOR emu sms send +1555000003 "Congratulations! You won $1000! Claim: http://amaz0n-winner.com/claim"
sleep 2

# Test 7: Safe URL (Netflix)
echo "✅ Test 7: Safe Netflix URL"
$ADB -s $EMULATOR emu sms send +1234567893 "New series available: https://www.netflix.com/browse"
sleep 2

# Test 8: Phishing URL (Bank scam)
echo "🚨 Test 8: Phishing - Banking Scam"
$ADB -s $EMULATOR emu sms send +1555000004 "Bank alert: Suspicious transaction. Verify: http://secure-banking-verify.xyz/login"
sleep 2

echo ""
echo "✅ All test SMS sent!"
echo "📱 Check the emulator for SecureTap notifications"
echo ""
echo "Expected Results:"
echo "  ✅ Safe URLs: Should show green notifications"
echo "  🚨 Phishing URLs: Should show red warning notifications"
echo ""
echo "Check logcat for detailed analysis:"
echo "  $ADB logcat -s SMSReceiver:* LocalMLDetector:*"
