#!/bin/bash

# Script to send test SMS messages to Android emulator
# Tests both safe and malicious SMS detection

ADB="$HOME/Library/Android/sdk/platform-tools/adb"

echo "📱 SecureTap SMS Testing Suite"
echo "================================"
echo ""

# Check if emulator is running
DEVICE=$($ADB devices | grep "emulator" | awk '{print $1}')
if [ -z "$DEVICE" ]; then
    echo "❌ No emulator detected. Please start an emulator first."
    exit 1
fi

echo "✅ Emulator detected: $DEVICE"
echo ""

# Function to send SMS
send_sms() {
    local sender=$1
    local message=$2
    local type=$3
    
    echo "📨 Sending $type SMS from $sender..."
    echo "   Message: $message"
    $ADB emu sms send "$sender" "$message"
    sleep 3
    echo ""
}

echo "🧪 Starting SMS Tests..."
echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "✅ SAFE SMS MESSAGES"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# SAFE SMS Messages
send_sms "+1234567890" "Hey! Are we still meeting for lunch tomorrow?" "SAFE"
send_sms "+1987654321" "Your Amazon package has been delivered. Track it at https://www.amazon.com/orders" "SAFE"
send_sms "+14155552671" "Meeting rescheduled to 3pm. Join via https://zoom.us/j/123456789" "SAFE"
send_sms "+13105551234" "Check out this article: https://www.nytimes.com/2024/technology/ai-trends" "SAFE"
send_sms "+16505551111" "Your Apple ID password was changed. If this wasn't you, visit https://appleid.apple.com" "SAFE"

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "🚨 MALICIOUS/PHISHING SMS MESSAGES"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""

# MALICIOUS SMS Messages
send_sms "+15551234567" "URGENT! Your account has been suspended! Verify immediately: http://apple-id-verify.com/suspended" "MALICIOUS"
send_sms "+15559876543" "Alert: Unusual activity detected! Confirm your identity now: http://paypa1-security.net/verify" "MALICIOUS"
send_sms "+15552223333" "Congratulations! You won $5000! Claim your prize: http://amaz0n-winner.com/claim" "MALICIOUS"
send_sms "+15554445555" "Package delivery failed! Reschedule now: http://fedex-redelivery.tk/schedule" "MALICIOUS"
send_sms "+15556667777" "Bank Alert: Suspicious transaction detected. Verify here: http://secure-banking-verify.xyz/login" "MALICIOUS"
send_sms "+15558889999" "COVID-19 test result ready. View immediately: http://health-results-portal.info/view" "MALICIOUS"
send_sms "+15551112222" "IRS: Tax refund approved! Claim $1850: http://irs-refund-portal.com/claim" "MALICIOUS"

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "✅ All test SMS messages sent!"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "📱 Check your emulator's SMS app to see the messages"
echo "🔔 SecureTap should show notifications for malicious SMS"
echo ""
echo "🧪 Test Summary:"
echo "   • Safe SMS sent: 5"
echo "   • Malicious SMS sent: 7"
echo "   • Total messages: 12"
echo ""
echo "💡 Tip: Open the SecureTap app to see detailed threat analysis"
