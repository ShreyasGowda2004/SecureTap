#!/usr/bin/env bash

# SecureTap Distribution Verification Script
echo "🔍 SecureTap Distribution Files Verification"
echo "============================================"

cd "$(dirname "$0")"

files=(
    "SecureTap-v1.0-signed.apk:5543018:Original APK file"
    "SecureTap-v1.0-signed.txt:5543018:Renamed for email compatibility"
    "SecureTap-v1.0.zip:4643740:ZIP archive for email"
    "SecureTap-v1.0-base64.txt:7390693:Base64 encoded version"
)

echo "📁 Checking distribution files..."
echo

all_good=true

for file_info in "${files[@]}"; do
    IFS=':' read -r filename expected_size description <<< "$file_info"
    
    if [[ -f "$filename" ]]; then
        actual_size=$(stat -f%z "$filename" 2>/dev/null || stat -c%s "$filename" 2>/dev/null)
        
        if [[ "$actual_size" == "$expected_size" ]]; then
            echo "✅ $filename ($actual_size bytes) - $description"
        else
            echo "⚠️  $filename (Size mismatch: expected $expected_size, got $actual_size)"
            all_good=false
        fi
    else
        echo "❌ $filename - File missing"
        all_good=false
    fi
done

echo
echo "📊 File Size Summary:"
echo "--------------------"
echo "APK Original:  5.4 MB (for direct installation)"
echo "ZIP Archive:   4.6 MB (16% smaller, best for email)"  
echo "TXT Rename:    5.4 MB (same as original, for WhatsApp)"
echo "Base64 Text:   7.4 MB (33% larger, guaranteed delivery)"

echo
if $all_good; then
    echo "🎉 All distribution files ready!"
    echo
    echo "📧 Recommended usage:"
    echo "  • Email attachments: Use SecureTap-v1.0.zip"
    echo "  • WhatsApp/Messages: Use SecureTap-v1.0-signed.txt" 
    echo "  • Cloud storage: Use SecureTap-v1.0-signed.apk"
    echo "  • Text-only platforms: Use SecureTap-v1.0-base64.txt"
else
    echo "❌ Some files are missing or corrupted"
    echo "Run the distribution creation commands again"
fi

echo
echo "🔐 Security verification:"
if command -v shasum >/dev/null 2>&1; then
    echo "APK SHA256: $(shasum -a 256 SecureTap-v1.0-signed.apk | cut -d' ' -f1)"
elif command -v sha256sum >/dev/null 2>&1; then
    echo "APK SHA256: $(sha256sum SecureTap-v1.0-signed.apk | cut -d' ' -f1)"
else
    echo "SHA256 verification tool not available"
fi