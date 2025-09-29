package com.smsecurity.app.utils

import java.util.regex.Pattern

object URLExtractor {
    
    private const val URL_PATTERN = 
        "(?:(?:https?|ftp)://)" +
        "(?:\\S+(?::\\S*)?@)?" +
        "(?:" +
            "(?:[1-9]\\d?|1\\d\\d|2[01]\\d|22[0-3])" +
            "(?:\\.(?:1?\\d{1,2}|2[0-4]\\d|25[0-5])){2}" +
            "(?:\\.(?:[1-9]\\d?|1\\d\\d|2[0-4]\\d|25[0-4]))" +
        "|" +
            "(?:(?:[a-z\\u00a1-\\uffff0-9]-*)*[a-z\\u00a1-\\uffff0-9]+)" +
            "(?:\\.(?:[a-z\\u00a1-\\uffff0-9]-*)*[a-z\\u00a1-\\uffff0-9]+)*" +
            "(?:\\.(?:[a-z\\u00a1-\\uffff]{2,}))" +
        ")" +
        "(?::\\d{2,5})?" +
        "(?:/\\S*)?"
        
    private val URL_REGEX = Pattern.compile(URL_PATTERN, Pattern.CASE_INSENSITIVE)
    
    fun extractUrls(text: String?): Array<String> {
        val urls = mutableListOf<String>()
        
        if (text.isNullOrBlank()) {
            return emptyArray()
        }
        
        val matcher = URL_REGEX.matcher(text)
        while (matcher.find()) {
            urls.add(matcher.group())
        }
        
        // Also check for URLs without protocol
        val words = text.split("\\s+".toRegex())
        for (word in words) {
            if (isLikelyUrl(word) && !urls.contains(word)) {
                // Add http prefix for analysis
                urls.add("http://$word")
            }
        }
        
        return urls.toTypedArray()
    }
    
    private fun isLikelyUrl(text: String): Boolean {
        // Simple heuristics for URLs without protocol
        if (text.contains(".") && text.length > 4) {
            // Check for common TLDs
            val lowerText = text.lowercase()
            return lowerText.contains(".com") || 
                   lowerText.contains(".org") || 
                   lowerText.contains(".net") || 
                   lowerText.contains(".edu") || 
                   lowerText.contains(".gov") ||
                   lowerText.contains(".co.") ||
                   lowerText.matches(Regex(".*\\.[a-z]{2,4}$"))
        }
        return false
    }
}