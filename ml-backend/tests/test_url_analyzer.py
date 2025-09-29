import pytest
import numpy as np
from models.url_analyzer import URLAnalyzer

class TestURLAnalyzer:
    def setup_method(self):
        """Setup for each test method"""
        self.analyzer = URLAnalyzer()
        self.analyzer._load_default_models()  # Load test models
    
    def test_extract_url_features(self):
        """Test URL feature extraction"""
        url = "https://secure-bank-update.tk/login?user=123&token=abc"
        features = self.analyzer.extract_url_features(url)
        
        # Check that all expected features are present
        expected_features = [
            'url_length', 'domain_length', 'path_length', 'query_length',
            'dot_count', 'hyphen_count', 'is_https', 'has_suspicious_tld'
        ]
        
        for feature in expected_features:
            assert feature in features
        
        # Verify some specific values
        assert features['is_https'] == 1
        assert features['has_suspicious_tld'] == 1  # .tk is suspicious
        assert features['url_length'] > 0
    
    def test_phishing_url_detection(self):
        """Test detection of obvious phishing URLs"""
        phishing_urls = [
            "http://secure-paypal-verify.tk/login",
            "https://amazon-security.ml/account",
            "http://192.168.1.1/bank-login"
        ]
        
        for url in phishing_urls:
            features = self.analyzer.extract_url_features(url)
            # Should detect suspicious characteristics
            assert features.get('has_suspicious_tld', 0) == 1 or \
                   features.get('has_ip', 0) == 1 or \
                   features.get('has_suspicious_keywords', 0) == 1
    
    def test_safe_url_features(self):
        """Test feature extraction for safe URLs"""
        safe_urls = [
            "https://google.com/search",
            "https://github.com/user/repo",
            "https://stackoverflow.com/questions"
        ]
        
        for url in safe_urls:
            features = self.analyzer.extract_url_features(url)
            assert features['is_https'] == 1
            assert features['has_suspicious_tld'] == 0
            assert features['has_ip'] == 0
    
    def test_url_analysis_pipeline(self):
        """Test complete URL analysis pipeline"""
        test_url = "https://secure-bank-update.tk/urgent-login"
        
        result = self.analyzer.analyze_url(test_url)
        
        # Check result structure
        required_keys = [
            'risk_level', 'confidence', 'supervised_score', 
            'anomaly_score', 'features', 'recommendations'
        ]
        
        for key in required_keys:
            assert key in result
        
        # Check value types and ranges
        assert result['risk_level'] in ['Safe', 'Suspicious', 'Phishing']
        assert 0 <= result['confidence'] <= 1
        assert isinstance(result['recommendations'], list)
    
    def test_ip_address_detection(self):
        """Test IP address detection in URLs"""
        ip_url = "http://192.168.1.1/login"
        features = self.analyzer.extract_url_features(ip_url)
        assert features['has_ip'] == 1
        
        domain_url = "https://example.com/login"
        features = self.analyzer.extract_url_features(domain_url)
        assert features['has_ip'] == 0
    
    def test_suspicious_keywords(self):
        """Test suspicious keyword detection"""
        suspicious_url = "https://secure-account-verify-urgent.com/suspended"
        features = self.analyzer.extract_url_features(suspicious_url)
        assert features['has_suspicious_keywords'] == 1
        
        normal_url = "https://example.com/home"
        features = self.analyzer.extract_url_features(normal_url)
        assert features['has_suspicious_keywords'] == 0

if __name__ == "__main__":
    pytest.main([__file__])