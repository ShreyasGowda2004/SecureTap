package com.smsecurity.app.activities

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.smsecurity.app.R
import com.smsecurity.app.utils.URLInterceptor

class URLTestActivity : AppCompatActivity() {
    
    private lateinit var urlInput: EditText
    private lateinit var testSafeButton: Button
    private lateinit var testMaliciousButton: Button
    private lateinit var testCustomButton: Button
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_url_test)
        
        setupToolbar()
        initializeViews()
        setupButtons()
        loadTestURLs()
    }
    
    private fun setupToolbar() {
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "🔗 URL Interception Test"
    }
    
    private fun initializeViews() {
        urlInput = findViewById(R.id.urlInput)
        testSafeButton = findViewById(R.id.testSafeButton)
        testMaliciousButton = findViewById(R.id.testMaliciousButton)
        testCustomButton = findViewById(R.id.testCustomButton)
    }
    
    private fun setupButtons() {
        testSafeButton.setOnClickListener {
            testURL("https://google.com", "Test - Safe URL")
        }
        
        testMaliciousButton.setOnClickListener {
            testURL("https://fake-bank-login.scammer.com/steal-credentials", "Test - Malicious URL")
        }
        
        testCustomButton.setOnClickListener {
            val customUrl = urlInput.text.toString().trim()
            if (customUrl.isNotEmpty()) {
                testURL(customUrl, "Test - Custom URL")
            } else {
                Toast.makeText(this, "Please enter a URL to test", Toast.LENGTH_SHORT).show()
            }
        }
    }
    
    private fun loadTestURLs() {
        urlInput.setText("https://suspicious-site.example.com/phishing")
    }
    
    private fun testURL(url: String, source: String) {
        Toast.makeText(this, "🔍 Testing URL interception for: $url", Toast.LENGTH_SHORT).show()
        
        // Use URLInterceptor to test the URL
        val wasIntercepted = URLInterceptor.interceptURL(this, url, source)
        
        if (wasIntercepted) {
            Toast.makeText(this, "✅ URL was intercepted for analysis", Toast.LENGTH_LONG).show()
        } else {
            Toast.makeText(this, "⚠️ URL was not intercepted (trusted domain)", Toast.LENGTH_LONG).show()
        }
    }
    
    override fun onSupportNavigateUp(): Boolean {
        finish()
        return true
    }
}