import re
import joblib
import numpy as np
import pandas as pd
from urllib.parse import urlparse
from sklearn.ensemble import RandomForestClassifier, IsolationForest
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.preprocessing import StandardScaler
from typing import Dict, Any, Tuple
import logging
from datetime import datetime
import os

logger = logging.getLogger(__name__)

class URLAnalyzer:
    def __init__(self):
        self.supervised_model = None
        self.anomaly_detector = None
        self.feature_scaler = None
        self.tfidf_vectorizer = None
        self.models_loaded = False
        
    def load_models(self):
        """Load trained models from disk"""
        try:
            model_dir = "models/trained"
            
            # Check if all model files exist
            required_files = [
                "supervised_model.joblib",
                "anomaly_detector.joblib", 
                "feature_scaler.joblib",
                "tfidf_vectorizer.joblib"
            ]
            
            all_exist = all(os.path.exists(f"{model_dir}/{file}") for file in required_files)
            
            if all_exist:
                self.supervised_model = joblib.load(f"{model_dir}/supervised_model.joblib")
                self.anomaly_detector = joblib.load(f"{model_dir}/anomaly_detector.joblib")
                self.feature_scaler = joblib.load(f"{model_dir}/feature_scaler.joblib")
                self.tfidf_vectorizer = joblib.load(f"{model_dir}/tfidf_vectorizer.joblib")
                self.models_loaded = True
                logger.info("All models loaded successfully")
            else:
                logger.warning("Trained models not found. Please run training first.")
                self._load_default_models()
                
        except Exception as e:
            logger.error(f"Failed to load models: {e}")
            self._load_default_models()
    
    def _load_default_models(self):
        """Load default/dummy models for testing"""
        logger.info("Loading default models with proper training...")
        
        self.supervised_model = RandomForestClassifier(n_estimators=100, random_state=42)
        self.anomaly_detector = IsolationForest(contamination=0.1, random_state=42)
        self.feature_scaler = StandardScaler()
        self.tfidf_vectorizer = TfidfVectorizer(max_features=1000, stop_words='english')
        
        # Create realistic training data
        urls = []
        labels = []
        
        # Safe URLs
        safe_urls = [
            "https://google.com", "https://github.com", "https://stackoverflow.com",
            "https://wikipedia.org", "https://amazon.com", "https://microsoft.com"
        ]
        for url in safe_urls * 50:  # Repeat to get more samples
            urls.append(url)
            labels.append(0)
            
        # Malicious URLs 
        malicious_urls = [
            "https://malicious-site.com/claim", "https://fake-bank.com/login",
            "https://phishing-bank.net/urgent", "https://secure-bank-verify.net/emergency",
            "https://fake-lottery.win-now.com/claim", "http://bit.ly/evil123"
        ]
        for url in malicious_urls * 50:  # Repeat to get more samples
            urls.append(url)
            labels.append(1)
            
        # Extract features for all URLs
        features = []
        for url in urls:
            url_features = self.extract_url_features(url)
            features.append(list(url_features.values()))
        
        features = np.array(features)
        
        # Train models
        self.feature_scaler.fit(features)
        scaled_features = self.feature_scaler.transform(features)
        
        self.tfidf_vectorizer.fit(urls)
        self.supervised_model.fit(scaled_features, labels)
        self.anomaly_detector.fit(scaled_features)
        
        self.models_loaded = True
        logger.info("Default models trained and loaded successfully")
    
    def extract_url_features(self, url: str) -> Dict[str, float]:
        """Extract comprehensive features from URL"""
        parsed = urlparse(url)
        
        # Basic URL structure features
        features = {
            'url_length': len(url),
            'domain_length': len(parsed.netloc) if parsed.netloc else 0,
            'path_length': len(parsed.path),
            'query_length': len(parsed.query) if parsed.query else 0,
            'fragment_length': len(parsed.fragment) if parsed.fragment else 0,
            
            # Character analysis
            'dot_count': url.count('.'),
            'hyphen_count': url.count('-'),
            'underscore_count': url.count('_'),
            'slash_count': url.count('/'),
            'question_mark_count': url.count('?'),
            'equal_count': url.count('='),
            'ampersand_count': url.count('&'),
            
            # Protocol and scheme
            'is_https': 1 if parsed.scheme == 'https' else 0,
            'is_http': 1 if parsed.scheme == 'http' else 0,
            
            # Suspicious patterns
            'has_ip': 1 if self._has_ip_address(parsed.netloc) else 0,
            'has_suspicious_tld': 1 if self._has_suspicious_tld(parsed.netloc) else 0,
            'has_suspicious_keywords': 1 if self._has_suspicious_keywords(url) else 0,
            
            # Domain analysis
            'subdomain_count': len(parsed.netloc.split('.')) - 2 if parsed.netloc else 0,
            'has_port': 1 if ':' in parsed.netloc and not parsed.netloc.startswith('[') else 0,
        }
        
        # Ratio features
        if len(url) > 0:
            features['digit_ratio'] = sum(c.isdigit() for c in url) / len(url)
            features['special_char_ratio'] = sum(not c.isalnum() and c != '.' for c in url) / len(url)
        else:
            features['digit_ratio'] = 0
            features['special_char_ratio'] = 0
        
        return features
    
    def _has_ip_address(self, netloc: str) -> bool:
        """Check if netloc contains IP address"""
        ip_pattern = r'\b(?:[0-9]{1,3}\.){3}[0-9]{1,3}\b'
        return bool(re.search(ip_pattern, netloc))
    
    def _has_suspicious_tld(self, netloc: str) -> bool:
        """Check for suspicious top-level domains"""
        suspicious_tlds = [
            '.tk', '.ml', '.ga', '.cf', '.click', '.download', '.loan', 
            '.racing', '.science', '.work', '.date', '.review', '.faith',
            '.cricket', '.win', '.bid', '.trade', '.accountant', '.stream'
        ]
        return any(netloc.endswith(tld) for tld in suspicious_tlds)
    
    def _has_suspicious_keywords(self, url: str) -> bool:
        """Check for suspicious keywords in URL"""
        # Banking and finance keywords
        banking_keywords = [
            'bank', 'paypal', 'chase', 'wells', 'citibank', 'bofa', 'hsbc',
            'visa', 'mastercard', 'amex', 'discover', 'credit', 'debit'
        ]
        
        # Tech company keywords
        tech_keywords = [
            'microsoft', 'apple', 'google', 'amazon', 'facebook', 'netflix',
            'spotify', 'dropbox', 'icloud', 'outlook', 'gmail', 'yahoo'
        ]
        
        # Urgency/scam keywords
        urgency_keywords = [
            'urgent', 'suspended', 'limited', 'expire', 'verify', 'confirm',
            'update', 'secure', 'alert', 'warning', 'action', 'immediate',
            'claim', 'prize', 'winner', 'congratulations', 'free', 'gift'
        ]
        
        # Action keywords
        action_keywords = [
            'login', 'signin', 'account', 'password', 'reset', 'unlock',
            'activate', 'suspend', 'disable', 'block', 'freeze'
        ]
        
        url_lower = url.lower()
        
        # Check for banking/finance terms (high risk if not official domain)
        banking_matches = sum(1 for keyword in banking_keywords if keyword in url_lower)
        tech_matches = sum(1 for keyword in tech_keywords if keyword in url_lower)  
        urgency_matches = sum(1 for keyword in urgency_keywords if keyword in url_lower)
        action_matches = sum(1 for keyword in action_keywords if keyword in url_lower)
        
        # Higher weight for combinations
        total_score = (banking_matches * 3) + (tech_matches * 3) + (urgency_matches * 2) + action_matches
        
        return total_score >= 2  # Lower threshold for better detection
    
    def analyze_url(self, url: str, sms_content: str = "", sender_info: str = "") -> Dict[str, Any]:
        """Comprehensive URL analysis using both models"""
        if not self.models_loaded:
            raise RuntimeError("Models not loaded")
        
        # Extract features
        url_features = self.extract_url_features(url)
        feature_vector = np.array(list(url_features.values())).reshape(1, -1)
        
        # Scale features
        scaled_features = self.feature_scaler.transform(feature_vector)
        
        # Supervised classification
        supervised_prob = self.supervised_model.predict_proba(scaled_features)[0]
        supervised_score = supervised_prob[1] if len(supervised_prob) > 1 else supervised_prob[0]
        
        # Anomaly detection
        anomaly_score = self.anomaly_detector.decision_function(scaled_features)[0]
        anomaly_score = (anomaly_score + 0.5) / 1.0  # Normalize to 0-1 range
        
        # Rule-based detection for obvious phishing patterns
        rule_based_score = self._calculate_rule_based_score(url, url_features, sms_content)
        
        # Combine all scores with rule-based having higher weight
        combined_score = (supervised_score * 0.4) + ((1 - anomaly_score) * 0.2) + (rule_based_score * 0.4)
        
        # Lower threshold for better detection
        is_malicious = combined_score > 0.3  # Reduced from default threshold
        confidence = combined_score
        return {
            "is_malicious": is_malicious,
            "confidence": confidence,
            "risk_factors": self._get_risk_factors(url_features, url, sms_content),
            "supervised_score": float(supervised_score),
            "anomaly_score": float(anomaly_score),
            "rule_based_score": float(rule_based_score),
            "combined_score": float(combined_score),
            "url_features": url_features
        }
    
    def _calculate_rule_based_score(self, url: str, features: Dict, sms_content: str) -> float:
        """Calculate risk score based on predefined rules"""
        score = 0.0
        
        # High-risk patterns
        if features.get('has_suspicious_tld', 0):
            score += 0.4
        
        if features.get('has_suspicious_keywords', 0):
            score += 0.3
            
        if features.get('has_ip', 0):
            score += 0.5
            
        # URL length suspicious patterns
        if features.get('url_length', 0) > 75:
            score += 0.2
            
        # Too many subdomains
        if features.get('subdomain_count', 0) > 3:
            score += 0.2
            
        # HTTP instead of HTTPS for login/banking
        if not features.get('is_https', 0) and any(word in url.lower() for word in ['login', 'bank', 'secure', 'account']):
            score += 0.3
            
        # SMS content analysis
        if sms_content:
            urgent_words = ['urgent', 'immediately', 'now', 'asap', 'expire', 'suspend', 'limited', 'alert']
            if any(word in sms_content.lower() for word in urgent_words):
                score += 0.2
                
        # URL shorteners
        shorteners = ['bit.ly', 'tinyurl', 't.co', 'goo.gl', 'ow.ly', 'short.link']
        if any(shortener in url.lower() for shortener in shorteners):
            score += 0.3
            
        return min(score, 1.0)  # Cap at 1.0
    
    def _get_risk_factors(self, features: Dict, url: str, sms_content: str) -> list:
        """Get list of identified risk factors"""
        factors = []
        
        if features.get('has_suspicious_tld', 0):
            factors.append("Suspicious top-level domain")
        if features.get('has_suspicious_keywords', 0):
            factors.append("Contains suspicious keywords")
        if features.get('has_ip', 0):
            factors.append("Uses IP address instead of domain")
        if features.get('url_length', 0) > 75:
            factors.append("Unusually long URL")
        if features.get('subdomain_count', 0) > 3:
            factors.append("Too many subdomains")
        if not features.get('is_https', 0):
            factors.append("Uses insecure HTTP protocol")
            
        # URL shortener check
        shorteners = ['bit.ly', 'tinyurl', 't.co', 'goo.gl']
        if any(shortener in url.lower() for shortener in shorteners):
            factors.append("URL shortener detected")
            
        if sms_content and any(word in sms_content.lower() for word in ['urgent', 'immediately', 'expire']):
            factors.append("Urgent language in SMS")
            
        return factors
    
    def _determine_risk_level(self, combined_score: float, supervised_score: float, 
                            anomaly_score: float, features: Dict) -> Tuple[str, float, list]:
        """Determine risk level and provide recommendations"""
        recommendations = []
        
        if combined_score > 0.7:
            risk_level = "Phishing"
            confidence = min(combined_score * 1.2, 0.95)
            recommendations = [
                "DO NOT click this link",
                "Report as suspicious",
                "Verify sender through alternative means",
                "Delete the message"
            ]
        elif combined_score > 0.4:
            risk_level = "Suspicious"
            confidence = combined_score
            recommendations = [
                "Exercise caution before clicking",
                "Verify the sender",
                "Check URL carefully for typos",
                "Use official website instead"
            ]
        else:
            risk_level = "Safe"
            confidence = 1 - combined_score
            recommendations = [
                "URL appears legitimate",
                "Still exercise general web safety"
            ]
        
        # Add specific feature-based recommendations
        if features.get('has_ip', 0):
            recommendations.append("WARNING: URL uses IP address instead of domain")
        if features.get('has_suspicious_keywords', 0):
            recommendations.append("Contains suspicious keywords")
        if not features.get('is_https', 0):
            recommendations.append("Not using secure HTTPS protocol")
            
        return risk_level, confidence, recommendations
    
    def get_model_status(self) -> Dict[str, Any]:
        """Get basic model status"""
        return {
            "models_loaded": self.models_loaded,
            "supervised_model": type(self.supervised_model).__name__ if self.supervised_model else None,
            "anomaly_detector": type(self.anomaly_detector).__name__ if self.anomaly_detector else None,
            "last_updated": datetime.now().isoformat()
        }
    
    def get_detailed_status(self) -> Dict[str, Any]:
        """Get detailed model status with metrics"""
        status = self.get_model_status()
        
        if self.models_loaded and hasattr(self.supervised_model, 'feature_importances_'):
            status["feature_importance"] = dict(zip(
                [f"feature_{i}" for i in range(len(self.supervised_model.feature_importances_))],
                self.supervised_model.feature_importances_.tolist()
            ))
        
        return status
    
    def retrain_models(self) -> Dict[str, Any]:
        """Retrain models with new data"""
        # This would be implemented to retrain with collected feedback
        return {"status": "Retraining not implemented yet"}