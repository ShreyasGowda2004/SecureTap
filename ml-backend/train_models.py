import pandas as pd
import numpy as np
from sklearn.ensemble import RandomForestClassifier, IsolationForest
from sklearn.model_selection import train_test_split, cross_val_score
from sklearn.preprocessing import StandardScaler
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.metrics import classification_report, confusion_matrix, roc_auc_score
import joblib
import logging
import os
from datetime import datetime
from models.url_analyzer import URLAnalyzer

# Configure logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

class ModelTrainer:
    def __init__(self):
        self.url_analyzer = URLAnalyzer()
        
    def generate_synthetic_data(self, n_samples=10000):
        """Generate synthetic training data with more realistic phishing patterns"""
        logger.info(f"Generating {n_samples} synthetic samples...")
        
        # Safe URL patterns
        safe_domains = [
            "google.com", "github.com", "stackoverflow.com", "wikipedia.org",
            "amazon.com", "microsoft.com", "apple.com", "facebook.com",
            "youtube.com", "linkedin.com", "twitter.com", "reddit.com",
            "gmail.com", "outlook.com", "yahoo.com", "cnn.com", "bbc.com"
        ]
        
        # Malicious URL patterns - more aggressive detection
        phishing_patterns = [
            # Banking phishing
            "chase-secure.verify-now.com", "bank-security.urgent-verify.net", 
            "secure-bank-verify.net", "fake-bank.com", "phishing-bank.net",
            "secure-bank-login.tk", "bank-urgent.download", "verify-bank.ml",
            
            # Generic scams
            "malicious-site.com", "fake-lottery.win-now.com", "btc-giveaway.earn-now.com",
            "urgent-action.scam", "claim-prize.fake", "win-money.scam",
            
            # Package/delivery scams  
            "ups-delivery.track-now.net", "amazon-delivery.update-now.com",
            "fedex-package.urgent-delivery.com", "dhl-tracking.verify-now.net",
            
            # URL shorteners (often used for phishing)
            "bit.ly", "tinyurl.com", "t.co", "goo.gl", "ow.ly",
            
            # Suspicious TLDs
            "example.tk", "suspicious.ml", "phishing.ga", "scam.cf",
            "fake.click", "malware.download", "virus.loan", "spam.racing"
        ]
        
        urls = []
        labels = []
        
        # Generate safe URLs
        for _ in range(n_samples // 2):
            domain = np.random.choice(safe_domains)
            path = np.random.choice(["", "/search", "/home", "/about", "/contact", "/products"])
            url = f"https://{domain}{path}"
            urls.append(url)
            labels.append(0)  # Safe
        
        # Generate phishing URLs - make them more obvious
        for _ in range(n_samples // 2):
            if np.random.random() > 0.3:  # 70% obvious phishing patterns
                domain = np.random.choice(phishing_patterns)
                path = np.random.choice(["/login", "/verify", "/secure", "/account", "/update", 
                                       "/claim", "/urgent-action", "/emergency", "/suspend"])
                # Add suspicious parameters
                if np.random.random() > 0.5:
                    params = np.random.choice(["?id=123", "?token=abc", "?urgent=true", "?claim=now"])
                    path += params
            else:  # 30% domain variations
                legit_base = np.random.choice([domain.split('.')[0] for domain in safe_domains])
                suspicious_tld = np.random.choice(['.tk', '.ml', '.ga', '.cf', '.click', '.download'])
                domain = f"{legit_base}-verify{suspicious_tld}"
                path = "/urgent-update"
            
            # Use http for some phishing (less secure)
            protocol = np.random.choice(["http://", "https://"], p=[0.3, 0.7])
            url = f"{protocol}{domain}{path}"
            urls.append(url)
            labels.append(1)  # Phishing
        
        return urls, labels
    
    def extract_features_batch(self, urls):
        """Extract features for batch of URLs"""
        logger.info("Extracting features from URLs...")
        features = []
        
        for url in urls:
            url_features = self.url_analyzer.extract_url_features(url)
            features.append(list(url_features.values()))
        
        return np.array(features)
    
    def train_supervised_model(self, X_train, y_train, X_test, y_test):
        """Train supervised classification model"""
        logger.info("Training supervised classification model...")
        
        # Scale features
        scaler = StandardScaler()
        X_train_scaled = scaler.fit_transform(X_train)
        X_test_scaled = scaler.transform(X_test)
        
        # Train Random Forest
        rf_model = RandomForestClassifier(
            n_estimators=100,
            max_depth=10,
            min_samples_split=5,
            random_state=42,
            n_jobs=-1
        )
        
        rf_model.fit(X_train_scaled, y_train)
        
        # Evaluate model
        train_score = rf_model.score(X_train_scaled, y_train)
        test_score = rf_model.score(X_test_scaled, y_test)
        
        y_pred = rf_model.predict(X_test_scaled)
        y_pred_proba = rf_model.predict_proba(X_test_scaled)[:, 1]
        
        logger.info(f"Supervised model - Train accuracy: {train_score:.3f}")
        logger.info(f"Supervised model - Test accuracy: {test_score:.3f}")
        logger.info(f"ROC AUC Score: {roc_auc_score(y_test, y_pred_proba):.3f}")
        
        print("\nClassification Report:")
        print(classification_report(y_test, y_pred, target_names=['Safe', 'Phishing']))
        
        return rf_model, scaler
    
    def train_anomaly_detector(self, X_train):
        """Train unsupervised anomaly detection model"""
        logger.info("Training anomaly detection model...")
        
        # Use only safe URLs for training anomaly detector
        # In practice, this would be unlabeled data or known safe URLs
        anomaly_detector = IsolationForest(
            contamination=0.1,  # Expected proportion of anomalies
            random_state=42,
            n_jobs=-1
        )
        
        anomaly_detector.fit(X_train)
        
        # Evaluate on training data
        anomaly_scores = anomaly_detector.decision_function(X_train)
        anomaly_labels = anomaly_detector.predict(X_train)
        
        anomaly_rate = (anomaly_labels == -1).mean()
        logger.info(f"Anomaly detection - Detected anomaly rate: {anomaly_rate:.3f}")
        
        return anomaly_detector
    
    def save_models(self, supervised_model, anomaly_detector, scaler, tfidf_vectorizer=None):
        """Save trained models to disk"""
        model_dir = "models/trained"
        os.makedirs(model_dir, exist_ok=True)
        
        logger.info(f"Saving models to {model_dir}...")
        
        joblib.dump(supervised_model, f"{model_dir}/supervised_model.joblib")
        joblib.dump(anomaly_detector, f"{model_dir}/anomaly_detector.joblib")
        joblib.dump(scaler, f"{model_dir}/feature_scaler.joblib")
        
        # Create a simple TfidfVectorizer for URL text features
        if tfidf_vectorizer is None:
            tfidf_vectorizer = TfidfVectorizer(max_features=1000, stop_words='english')
            # Fit on some dummy data
            dummy_texts = ["example text", "sample url", "phishing attempt", "secure login"]
            tfidf_vectorizer.fit(dummy_texts)
        
        joblib.dump(tfidf_vectorizer, f"{model_dir}/tfidf_vectorizer.joblib")
        
        # Save model metadata
        metadata = {
            "training_date": datetime.now().isoformat(),
            "model_versions": {
                "supervised": "RandomForestClassifier",
                "anomaly": "IsolationForest"
            },
            "feature_count": supervised_model.n_features_in_
        }
        
        import json
        with open(f"{model_dir}/metadata.json", "w") as f:
            json.dump(metadata, f, indent=2)
        
        logger.info("Models saved successfully!")
    
    def train_all_models(self):
        """Complete training pipeline"""
        logger.info("Starting complete model training pipeline...")
        
        # Generate synthetic data
        urls, labels = self.generate_synthetic_data(10000)
        
        # Extract features
        X = self.extract_features_batch(urls)
        y = np.array(labels)
        
        # Split data
        X_train, X_test, y_train, y_test = train_test_split(
            X, y, test_size=0.2, random_state=42, stratify=y
        )
        
        logger.info(f"Training set size: {X_train.shape[0]}")
        logger.info(f"Test set size: {X_test.shape[0]}")
        logger.info(f"Feature count: {X_train.shape[1]}")
        
        # Train supervised model
        supervised_model, scaler = self.train_supervised_model(X_train, y_train, X_test, y_test)
        
        # Train anomaly detector (using scaled features from safe URLs only)
        X_train_safe = X_train[y_train == 0]  # Only safe URLs
        X_train_safe_scaled = scaler.transform(X_train_safe)
        anomaly_detector = self.train_anomaly_detector(X_train_safe_scaled)
        
        # Save models
        self.save_models(supervised_model, anomaly_detector, scaler)
        
        logger.info("Model training pipeline completed successfully!")
        return supervised_model, anomaly_detector, scaler

if __name__ == "__main__":
    trainer = ModelTrainer()
    trainer.train_all_models()