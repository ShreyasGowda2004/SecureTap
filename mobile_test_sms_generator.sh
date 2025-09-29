#!/bin/bash

# 📱 SecureTap Mobile Testing Script
# Use this to generate test SMS messages for mobile testing

echo "🎯 SecureTap Mobile Testing - Fake SMS Generator"
echo "================================================"
echo ""
echo "📱 COPY AND SEND THESE TEST MESSAGES TO YOUR PHONE:"
echo ""

echo "🚨 TEST 1 - Bank Phishing:"
echo "From: Security Alert"
echo "Message: URGENT! Your account has been suspended. Verify immediately: https://secure-bank-verify.fake/urgent?id=abc123"
echo ""

echo "🎁 TEST 2 - Prize Scam:"
echo "From: Winner Alert" 
echo "Message: Congratulations! You won $25,000! Claim your prize: https://lottery-winner.scam/claim?code=WIN2024"
echo ""

echo "📦 TEST 3 - Delivery Scam:"
echo "From: Package Alert"
echo "Message: Your package delivery failed. Reschedule: https://delivery-update.fake/reschedule?pkg=ABC123"
echo ""

echo "💳 TEST 4 - Credit Card Scam:"
echo "From: Card Security"
echo "Message: Suspicious activity detected! Secure your account: https://card-protect.phish/verify?alert=urgent"
echo ""

echo "✅ TEST 5 - Legitimate URL (should show low/no warning):"
echo "From: Apple Support"
echo "Message: Your device support information: https://www.apple.com/support"
echo ""

echo "🧪 TESTING INSTRUCTIONS:"
echo "1. Send ANY of these messages to your SecureTap-installed phone"
echo "2. When you receive the SMS, TAP the URL link"
echo "3. SecureTap should intercept and show a threat warning"
echo "4. Test the Block/Proceed/Report buttons"
echo "5. Verify the threat confidence scores appear correctly"
echo ""

echo "🔍 WHAT TO EXPECT:"
echo "- Professional security warning dialog"
echo "- Threat level indicators (HIGH/MEDIUM/LOW)"
echo "- Confidence percentage scores"
echo "- Clear action buttons with cyber security theme"
echo ""