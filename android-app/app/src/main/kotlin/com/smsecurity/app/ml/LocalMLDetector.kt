package com.smsecurity.app.ml

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.io.InputStreamReader
import java.net.URL
import kotlin.math.max

/**
 * On-device ML-powered URL threat detector
 * No backend required - runs 100% locally
 */
class LocalMLDetector(private val context: Context) {
    
    private var config: MLConfig? = null
    private val gson = Gson()
    
    data class MLConfig(
        val model_version: String,
        val feature_names: List<String>,
        val legitimate_domains: List<String>,
        val suspicious_tlds: List<String>,
        val phishing_keywords: List<String>,
        val weights: Map<String, Int>,
        val thresholds: Map<String, Int>
    )
    
    data class ThreatAnalysis(
        val isMalicious: Boolean,
        val confidence: Float,
        val riskScore: Int,
        val riskFactors: List<String>,
        val threatLevel: String
    )
    
    init {
        loadMLConfig()
    }
    
    private fun loadMLConfig() {
        try {
            val inputStream = context.assets.open("android_ml_config.json")
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<MLConfig>() {}.type
            config = gson.fromJson(reader, type)
            reader.close()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Analyze URL for threats using ML-based features
     */
    fun analyzeURL(urlString: String): ThreatAnalysis {
        if (config == null) {
            return ThreatAnalysis(
                isMalicious = true,
                confidence = 50f,
                riskScore = 50,
                riskFactors = listOf("ML config not loaded"),
                threatLevel = "UNKNOWN"
            )
        }
        
        val riskFactors = mutableListOf<String>()
        var riskScore = 0
        
        try {
            val url = URL(urlString)
            val domain = url.host.lowercase()
            val path = url.path.lowercase()
            val fullUrl = urlString.lowercase()
            
            // Feature 1: Check against legitimate domains whitelist
            val isLegitimate = config!!.legitimate_domains.any { 
                domain.endsWith(it) || domain == it 
            }
            
            if (isLegitimate) {
                riskScore += config!!.weights["legitimate_domain"] ?: -100
                // If it's a known legitimate domain, return safe immediately
                return ThreatAnalysis(
                    isMalicious = false,
                    confidence = 99f,
                    riskScore = riskScore,
                    riskFactors = listOf("Verified legitimate domain"),
                    threatLevel = "SAFE"
                )
            }
            
            // NEW: Unknown domain starts with a base risk score
            riskScore += 30  // Unknown domains are inherently risky
            riskFactors.add("Unknown/unverified domain")
            
            // Feature 2: Check for suspicious TLDs
            config!!.suspicious_tlds.forEach { tld ->
                if (domain.endsWith(tld)) {
                    riskScore += config!!.weights["suspicious_tld"] ?: 50
                    riskFactors.add("Suspicious TLD: $tld")
                }
            }
            
            // Feature 3: Check for IP address instead of domain
            if (domain.matches(Regex("\\d+\\.\\d+\\.\\d+\\.\\d+"))) {
                riskScore += config!!.weights["has_ip"] ?: 40
                riskFactors.add("Uses IP address instead of domain")
            }
            
            // Feature 4: Check for HTTPS
            if (url.protocol != "https") {
                riskScore += config!!.weights["no_https"] ?: 30
                riskFactors.add("No HTTPS encryption")
            }
            
            // Feature 5: URL length
            if (fullUrl.length > 75) {
                riskScore += config!!.weights["long_url"] ?: 20
                riskFactors.add("Unusually long URL")
            }
            
            // Feature 6: Subdomain count
            val subdomainCount = domain.count { it == '.' } - 1
            if (subdomainCount > 2) {
                riskScore += config!!.weights["many_subdomains"] ?: 25
                riskFactors.add("Multiple subdomains ($subdomainCount)")
            }
            
            // Feature 7: Check for phishing keywords in URL
            config!!.phishing_keywords.forEach { keyword ->
                if (fullUrl.contains(keyword)) {
                    riskScore += config!!.weights["has_phishing_keyword"] ?: 35
                    riskFactors.add("Phishing keyword: $keyword")
                }
            }
            
            // NEW Feature 7.5: Check for suspicious words in domain name
            val suspiciousDomainWords = listOf(
                "fake", "free", "secure", "verify", "login", "signin", "account",
                "update", "confirm", "banking", "bank", "paypal", "amazon", "apple",
                "microsoft", "google", "facebook", "netflix", "support", "help",
                "service", "customer", "official", "alert", "warning", "urgent",
                "suspended", "locked", "expire", "winner", "prize", "reward"
            )
            suspiciousDomainWords.forEach { word ->
                if (domain.contains(word)) {
                    riskScore += 40
                    riskFactors.add("Suspicious word in domain: $word")
                }
            }
            
            // NEW Feature 7.6: Check for hyphens in domain (common in phishing)
            val hyphenCount = domain.count { it == '-' }
            if (hyphenCount >= 2) {
                riskScore += 35
                riskFactors.add("Multiple hyphens in domain ($hyphenCount)")
            } else if (hyphenCount == 1) {
                riskScore += 15
                riskFactors.add("Hyphen in domain name")
            }
            
            // Feature 8: Character substitution detection (homograph attacks)
            val suspiciousChars = listOf('0' to 'o', '1' to 'l', '1' to 'i', '3' to 'e', '5' to 's', '7' to 't')
            val hasSuspiciousSubstitution = suspiciousChars.any { (digit, _) ->
                domain.contains(digit) && domain.matches(Regex(".*[a-z]+.*"))
            }
            
            if (hasSuspiciousSubstitution) {
                riskScore += config!!.weights["char_substitution"] ?: 45
                riskFactors.add("Suspicious character substitution")
            }
            
            // Feature 9: Check for brand impersonation
            val knownBrands = listOf("paypal", "amazon", "apple", "google", "microsoft", "facebook", "netflix", "bank", "chase", "wells", "citi")
            knownBrands.forEach { brand ->
                if (domain.contains(brand) && !isLegitimate) {
                    // Check if it's trying to impersonate (e.g., paypa1, amaz0n)
                    if (domain != "$brand.com" && domain != "www.$brand.com") {
                        riskScore += 60
                        riskFactors.add("Possible $brand impersonation")
                    }
                }
            }
            
            // NEW Feature 10: Check for sensitive paths
            val sensitivePaths = listOf("/login", "/signin", "/verify", "/confirm", "/account", "/password", "/reset", "/update", "/secure")
            sensitivePaths.forEach { sensitivePath ->
                if (path.contains(sensitivePath)) {
                    riskScore += 25
                    riskFactors.add("Sensitive path: $sensitivePath")
                }
            }
            
            // Determine threat level and confidence
            val threatLevel: String
            val isMalicious: Boolean
            val confidence: Float
            
            // Adjusted thresholds for better detection
            when {
                riskScore < 20 -> {
                    threatLevel = "SAFE"
                    isMalicious = false
                    confidence = 85f
                }
                riskScore < 50 -> {
                    threatLevel = "LOW"
                    isMalicious = false
                    confidence = 70f
                }
                riskScore < 80 -> {
                    threatLevel = "MEDIUM"
                    isMalicious = true
                    confidence = 80f
                }
                else -> {
                    threatLevel = "HIGH"
                    isMalicious = true
                    confidence = 95f
                }
            }
            
            if (riskFactors.isEmpty()) {
                riskFactors.add("URL appears safe")
            }
            
            return ThreatAnalysis(
                isMalicious = isMalicious,
                confidence = confidence,
                riskScore = riskScore,
                riskFactors = riskFactors,
                threatLevel = threatLevel
            )
            
        } catch (e: Exception) {
            return ThreatAnalysis(
                isMalicious = true,
                confidence = 60f,
                riskScore = 75,
                riskFactors = listOf("Invalid URL format"),
                threatLevel = "MEDIUM"
            )
        }
    }
    
    /**
     * Analyze SMS content for threats
     */
    fun analyzeSMS(smsContent: String, sender: String): ThreatAnalysis {
        val riskFactors = mutableListOf<String>()
        var riskScore = 0
        
        // Extract URLs from SMS
        val urlPattern = Regex("https?://[^\\s]+")
        val urls = urlPattern.findAll(smsContent).map { it.value }.toList()
        
        if (urls.isNotEmpty()) {
            // Analyze each URL
            val urlAnalysis = urls.map { analyzeURL(it) }
            val maxRisk = urlAnalysis.maxByOrNull { it.riskScore }
            
            if (maxRisk != null && maxRisk.isMalicious) {
                return maxRisk.copy(
                    riskFactors = maxRisk.riskFactors + "Found in SMS message"
                )
            }
        }
        
        // Check SMS content for phishing patterns
        val smsLower = smsContent.lowercase()
        
        // Urgency indicators
        val urgencyWords = listOf("urgent", "immediately", "now", "expire", "suspend", "locked", "blocked")
        urgencyWords.forEach { word ->
            if (smsLower.contains(word)) {
                riskScore += 25
                riskFactors.add("Urgency indicator: $word")
            }
        }
        
        // Action requests
        val actionWords = listOf("click", "verify", "confirm", "update", "validate", "reset")
        actionWords.forEach { word ->
            if (smsLower.contains(word)) {
                riskScore += 20
                riskFactors.add("Action request: $word")
            }
        }
        
        // Prize/money scams
        if (smsLower.contains("won") || smsLower.contains("winner") || smsLower.contains("prize") || 
            smsLower.contains("reward") || smsLower.contains("refund")) {
            riskScore += 40
            riskFactors.add("Prize/money scam indicator")
        }
        
        // Check sender
        if (sender.matches(Regex("\\d+"))) {
            // Numeric sender (shortcode is ok, but long numbers are suspicious)
            if (sender.length > 6) {
                riskScore += 15
                riskFactors.add("Suspicious sender number")
            }
        }
        
        val isMalicious = riskScore >= 50
        val confidence = when {
            riskScore > 100 -> 95f
            riskScore > 75 -> 85f
            riskScore > 50 -> 75f
            else -> 60f
        }
        
        val threatLevel = when {
            riskScore < 30 -> "LOW"
            riskScore < 70 -> "MEDIUM"
            else -> "HIGH"
        }
        
        if (riskFactors.isEmpty()) {
            riskFactors.add("Message appears safe")
        }
        
        return ThreatAnalysis(
            isMalicious = isMalicious,
            confidence = confidence,
            riskScore = riskScore,
            riskFactors = riskFactors,
            threatLevel = threatLevel
        )
    }
}
