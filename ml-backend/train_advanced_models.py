# 🎯 Enhanced ML Training with Real Datasets
# This script downloads and trains on legitimate phishing/safe URL datasets

import pandas as pd
import numpy as np
import requests
import zipfile
import os
from sklearn.model_selection import train_test_split
from sklearn.ensemble import RandomForestClassifier, IsolationForest
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.linear_model import LogisticRegression
from sklearn.svm import SVC
from sklearn.cluster import KMeans
from sklearn.metrics import classification_report, accuracy_score
from sklearn.preprocessing import StandardScaler
import re
import pickle
from urllib.parse import urlparse
import joblib

class AdvancedURLDetector:
    def __init__(self):
        self.supervised_model = None
        self.unsupervised_model = None
        self.tfidf_vectorizer = None
        self.scaler = None
        self.feature_names = None
        
    def download_datasets(self):
        """Download real phishing and legitimate URL datasets"""
        print("📥 Downloading URL datasets...")
        
        datasets = {
            # Phishing domains dataset (updated working URL)
            'phishing_domains': 'https://raw.githubusercontent.com/Phishing-Database/Phishing.Database/master/phishing-domains-ACTIVE.txt',
            # Phishing links dataset (updated working URL)
            'phishing_links': 'https://raw.githubusercontent.com/Phishing-Database/Phishing.Database/master/phishing-links-ACTIVE.txt'
        }
        
        # Create comprehensive dataset
        urls_data = []
        labels = []
        
        # Download and process ALL phishing domains
        try:
            print("📥 Downloading ALL phishing domains...")
            response = requests.get(datasets['phishing_domains'], timeout=120)  # 2 minute timeout
            if response.status_code == 200:
                phishing_domains = response.text.strip().split('\n')
                domain_count = 0
                # Process ALL domains without limit
                for domain in phishing_domains:
                    domain = domain.strip()
                    if domain and not domain.startswith('#') and '.' in domain and len(domain) > 3:
                        # Convert domain to full URL
                        phishing_url = f"http://{domain}"
                        urls_data.append(phishing_url)
                        labels.append(1)  # 1 = phishing
                        domain_count += 1
                        
                        # Also add HTTPS variant
                        phishing_url_https = f"https://{domain}"
                        urls_data.append(phishing_url_https)
                        labels.append(1)  # 1 = phishing
                        domain_count += 1
                        
                print(f"✅ Added {domain_count} phishing domains (HTTP + HTTPS variants)")
            else:
                print(f"❌ Failed to download phishing domains. Status code: {response.status_code}")
        except Exception as e:
            print(f"⚠️ Failed to download phishing domains: {e}")
        
        # Download and process ALL phishing links
        try:
            print("📥 Downloading ALL phishing links...")
            response = requests.get(datasets['phishing_links'], timeout=120)  # 2 minute timeout
            if response.status_code == 200:
                phishing_links = response.text.strip().split('\n')
                link_count = 0
                # Process ALL links without limit
                for link in phishing_links:
                    link = link.strip()
                    if link and not link.startswith('#') and (link.startswith('http') or link.startswith('https')):
                        urls_data.append(link)
                        labels.append(1)  # 1 = phishing
                        link_count += 1
                print(f"✅ Added {link_count} phishing links")
            else:
                print(f"❌ Failed to download phishing links. Status code: {response.status_code}")
        except Exception as e:
            print(f"⚠️ Failed to download phishing links: {e}")
        
        # Create legitimate URLs from popular domains (massively expanded list)
        legitimate_base_urls = [
            # Major tech companies
            'https://www.google.com', 'https://www.youtube.com', 'https://www.facebook.com',
            'https://www.amazon.com', 'https://www.wikipedia.org', 'https://www.twitter.com',
            'https://www.instagram.com', 'https://www.linkedin.com', 'https://www.reddit.com',
            'https://www.apple.com', 'https://www.microsoft.com', 'https://www.github.com',
            'https://www.stackoverflow.com', 'https://www.netflix.com', 'https://www.spotify.com',
            'https://www.ebay.com', 'https://www.paypal.com', 'https://www.dropbox.com',
            'https://www.adobe.com', 'https://www.salesforce.com', 'https://www.zoom.us',
            'https://www.slack.com', 'https://www.uber.com', 'https://www.airbnb.com',
            'https://www.booking.com', 'https://www.expedia.com', 'https://www.cnn.com',
            'https://www.bbc.com', 'https://www.nytimes.com', 'https://www.guardian.com',
            'https://www.reuters.com', 'https://www.bloomberg.com', 'https://www.forbes.com',
            'https://www.techcrunch.com', 'https://www.wired.com', 'https://www.theverge.com',
            
            # Banking and financial institutions
            'https://www.chase.com', 'https://www.bankofamerica.com', 'https://www.wellsfargo.com',
            'https://www.citibank.com', 'https://www.hsbc.com', 'https://www.visa.com',
            'https://www.mastercard.com', 'https://www.americanexpress.com', 'https://www.discover.com',
            'https://www.capitalone.com', 'https://www.usbank.com', 'https://www.tdbank.com',
            'https://www.pnc.com', 'https://www.regions.com', 'https://www.ally.com',
            
            # More tech companies
            'https://www.oracle.com', 'https://www.ibm.com', 'https://www.intel.com',
            'https://www.cisco.com', 'https://www.vmware.com', 'https://www.nvidia.com',
            'https://www.amd.com', 'https://www.qualcomm.com', 'https://www.broadcom.com',
            'https://www.dell.com', 'https://www.hp.com', 'https://www.lenovo.com',
            
            # Government and educational sites
            'https://www.gov.uk', 'https://www.usa.gov', 'https://www.nih.gov',
            'https://www.cdc.gov', 'https://www.nasa.gov', 'https://www.sec.gov',
            'https://www.irs.gov', 'https://www.fda.gov', 'https://www.treasury.gov',
            'https://www.harvard.edu', 'https://www.mit.edu', 'https://www.stanford.edu',
            'https://www.berkeley.edu', 'https://www.yale.edu', 'https://www.princeton.edu',
            'https://www.columbia.edu', 'https://www.nyu.edu', 'https://www.uchicago.edu',
            
            # E-commerce and retail
            'https://www.walmart.com', 'https://www.target.com', 'https://www.bestbuy.com',
            'https://www.costco.com', 'https://www.homedepot.com', 'https://www.lowes.com',
            'https://www.macys.com', 'https://www.nordstrom.com', 'https://www.kohls.com',
            'https://www.jcpenney.com', 'https://www.sears.com', 'https://www.overstock.com',
            
            # Media and entertainment
            'https://www.espn.com', 'https://www.fox.com', 'https://www.nbc.com',
            'https://www.cbs.com', 'https://www.abc.com', 'https://www.hulu.com',
            'https://www.disneyplus.com', 'https://www.hbo.com', 'https://www.paramount.com',
            'https://www.twitch.tv', 'https://www.tiktok.com', 'https://www.snapchat.com',
            
            # Cloud and software services
            'https://aws.amazon.com', 'https://cloud.google.com', 'https://azure.microsoft.com',
            'https://www.atlassian.com', 'https://www.trello.com', 'https://www.notion.so',
            'https://www.asana.com', 'https://www.monday.com', 'https://www.zendesk.com',
            
            # More popular websites
            'https://www.stackoverflow.com', 'https://www.w3schools.com', 'https://www.mozilla.org',
            'https://www.chrome.com', 'https://www.firefox.com', 'https://www.opera.com',
            'https://www.brave.com', 'https://www.edge.microsoft.com'
        ]
        
        # Add legitimate URLs from base list
        for url in legitimate_base_urls:
            urls_data.append(url)
            labels.append(0)  # 0 = legitimate
            
        # Add many more variations of legitimate URLs to balance the dataset
        legitimate_domains = [
            # Major tech companies
            'google.com', 'amazon.com', 'apple.com', 'microsoft.com', 'facebook.com',
            'youtube.com', 'wikipedia.org', 'twitter.com', 'instagram.com', 'linkedin.com',
            'reddit.com', 'github.com', 'stackoverflow.com', 'netflix.com', 'spotify.com',
            'ebay.com', 'paypal.com', 'dropbox.com', 'adobe.com', 'salesforce.com',
            
            # Banking and financial
            'chase.com', 'bankofamerica.com', 'wellsfargo.com', 'visa.com', 'mastercard.com',
            'citibank.com', 'hsbc.com', 'americanexpress.com', 'discover.com', 'capitalone.com',
            'usbank.com', 'tdbank.com', 'pnc.com', 'regions.com', 'ally.com',
            
            # Tech companies
            'oracle.com', 'ibm.com', 'intel.com', 'cisco.com', 'nvidia.com',
            'amd.com', 'qualcomm.com', 'vmware.com', 'dell.com', 'hp.com', 'lenovo.com',
            
            # E-commerce and retail
            'walmart.com', 'target.com', 'bestbuy.com', 'costco.com', 'homedepot.com',
            'lowes.com', 'macys.com', 'nordstrom.com', 'kohls.com', 'jcpenney.com',
            'overstock.com', 'wayfair.com', 'etsy.com', 'alibaba.com', 'aliexpress.com',
            
            # Media and news
            'cnn.com', 'bbc.com', 'nytimes.com', 'reuters.com', 'bloomberg.com',
            'washingtonpost.com', 'wsj.com', 'usatoday.com', 'foxnews.com', 'nbcnews.com',
            'abcnews.go.com', 'cbsnews.com', 'npr.org', 'pbs.org', 'time.com',
            
            # Government and education
            'gov.uk', 'usa.gov', 'nih.gov', 'cdc.gov', 'nasa.gov', 'sec.gov',
            'irs.gov', 'fda.gov', 'treasury.gov', 'whitehouse.gov', 'congress.gov',
            'harvard.edu', 'mit.edu', 'stanford.edu', 'berkeley.edu', 'yale.edu',
            'princeton.edu', 'columbia.edu', 'nyu.edu', 'uchicago.edu', 'caltech.edu',
            
            # Cloud and software services
            'aws.amazon.com', 'cloud.google.com', 'azure.microsoft.com', 'digitalocean.com',
            'heroku.com', 'atlassian.com', 'trello.com', 'notion.so', 'asana.com',
            'slack.com', 'discord.com', 'zoom.us', 'skype.com', 'teams.microsoft.com',
            
            # Entertainment and streaming
            'hulu.com', 'disneyplus.com', 'hbo.com', 'paramount.com', 'peacocktv.com',
            'twitch.tv', 'tiktok.com', 'snapchat.com', 'whatsapp.com', 'telegram.org',
            
            # Travel and booking
            'booking.com', 'expedia.com', 'airbnb.com', 'uber.com', 'lyft.com',
            'tripadvisor.com', 'kayak.com', 'priceline.com', 'hotels.com', 'orbitz.com',
            
            # Additional popular sites
            'mozilla.org', 'w3schools.com', 'stackoverflow.com', 'medium.com', 'quora.com',
            'pinterest.com', 'tumblr.com', 'flickr.com', 'vimeo.com', 'soundcloud.com'
        ]
        
        # Generate many legitimate URL variations to balance the dataset
        legitimate_url_count = 0
        for domain in legitimate_domains:
            # Add various page paths (increased from 20 to 50)
            paths = ['/home', '/about', '/contact', '/support', '/help', '/login', '/account',
                    '/products', '/services', '/news', '/blog', '/search', '/settings', '/profile',
                    '/dashboard', '/checkout', '/cart', '/security', '/privacy', '/terms',
                    '/billing', '/orders', '/history', '/favorites', '/wishlist', '/compare',
                    '/reviews', '/ratings', '/feedback', '/testimonials', '/gallery', '/portfolio',
                    '/download', '/upload', '/share', '/subscribe', '/newsletter', '/events',
                    '/careers', '/jobs', '/apply', '/team', '/management', '/board', '/investors',
                    '/press', '/media', '/resources', '/documentation', '/tutorials', '/guides']
            for path in paths:
                legitimate_variation = f"https://www.{domain}{path}"
                urls_data.append(legitimate_variation)
                labels.append(0)
                legitimate_url_count += 1
            
            # Add subdomain variations (increased from 8 to 20)
            subdomains = ['www', 'support', 'help', 'mail', 'secure', 'login', 'api', 'docs',
                         'admin', 'user', 'account', 'billing', 'shop', 'store', 'news', 'blog',
                         'community', 'forum', 'cdn', 'static']
            for subdomain in subdomains:
                subdomain_url = f"https://{subdomain}.{domain}"
                urls_data.append(subdomain_url)
                labels.append(0)
                legitimate_url_count += 1
                
            # Add different protocols and paths
            for protocol in ['http', 'https']:
                base_url = f"{protocol}://{domain}"
                urls_data.append(base_url)
                labels.append(0)
                legitimate_url_count += 1
                
                # Add query parameters for each protocol
                query_variations = ['?page=1', '?id=123', '?user=admin', '?search=test',
                                  '?category=tech', '?sort=date', '?filter=active', '?limit=10']
                for query in query_variations:
                    query_url = f"{protocol}://{domain}{query}"
                    urls_data.append(query_url)
                    labels.append(0)
                    legitimate_url_count += 1
        
        print(f"📊 Dataset Summary:")
        print(f"   • Legitimate URLs: {len([l for l in labels if l == 0])}")
        print(f"   • Phishing URLs: {len([l for l in labels if l == 1])}")
        print(f"   • Total URLs: {len(urls_data)}")
        
        total_phishing = sum(1 for label in labels if label == 1)
        total_legitimate = sum(1 for label in labels if label == 0)
        if total_phishing > 0 and total_legitimate > 0:
            ratio = total_phishing / total_legitimate
            print(f"   ⚖️ Phishing:Legitimate ratio: {ratio:.2f}:1")
            
        return urls_data, labels
    
    def extract_features(self, url):
        """Extract comprehensive features from URL"""
        features = {}
        
        try:
            parsed = urlparse(url)
            domain = parsed.netloc.lower()
            path = parsed.path.lower()
            query = parsed.query.lower()
            
            # Basic features
            features['url_length'] = len(url)
            features['domain_length'] = len(domain)
            features['path_length'] = len(path)
            features['num_dots'] = url.count('.')
            features['num_hyphens'] = url.count('-')
            features['num_underscores'] = url.count('_')
            features['num_slashes'] = url.count('/')
            features['num_digits'] = sum(c.isdigit() for c in url)
            
            # Protocol features
            features['is_https'] = 1 if parsed.scheme == 'https' else 0
            features['has_port'] = 1 if parsed.port else 0
            
            # Domain features
            features['has_ip'] = 1 if re.match(r'\d+\.\d+\.\d+\.\d+', domain) else 0
            features['domain_has_digits'] = 1 if any(c.isdigit() for c in domain) else 0
            features['subdomain_count'] = len(domain.split('.')) - 2 if len(domain.split('.')) > 2 else 0
            
            # Suspicious keywords
            suspicious_keywords = [
                'urgent', 'suspend', 'verify', 'confirm', 'update', 'secure',
                'alert', 'warning', 'expired', 'limited', 'act', 'now',
                'click', 'here', 'account', 'banking', 'paypal', 'amazon'
            ]
            
            for keyword in suspicious_keywords:
                features[f'has_{keyword}'] = 1 if keyword in url.lower() else 0
            
            # Character replacement patterns (common in phishing)
            replacements = {'0': 'o', '1': 'l', '3': 'e', '5': 's', '@': 'a'}
            features['has_char_replacement'] = 0
            for char, replacement in replacements.items():
                if char in domain:
                    features['has_char_replacement'] = 1
                    break
            
            # Legitimate domain whitelist check
            legitimate_domains = [
                'google.com', 'youtube.com', 'facebook.com', 'amazon.com', 'wikipedia.org',
                'twitter.com', 'instagram.com', 'linkedin.com', 'reddit.com', 'apple.com',
                'microsoft.com', 'github.com', 'stackoverflow.com', 'netflix.com', 'spotify.com',
                'ebay.com', 'paypal.com', 'dropbox.com', 'adobe.com', 'salesforce.com',
                'chase.com', 'bankofamerica.com', 'wellsfargo.com', 'citibank.com', 'visa.com',
                'mastercard.com', 'americanexpress.com', 'walmart.com', 'target.com'
            ]
            
            features['is_legitimate_domain'] = 0
            for legit_domain in legitimate_domains:
                if legit_domain in domain:
                    features['is_legitimate_domain'] = 1
                    break
            
            # Domain reputation features
            features['is_well_known'] = 1 if any(known in domain for known in 
                ['google', 'amazon', 'apple', 'microsoft', 'facebook', 'youtube', 'wikipedia']) else 0
            
            # TLD features
            common_tlds = ['.com', '.org', '.net', '.edu', '.gov']
            features['has_common_tld'] = 1 if any(url.endswith(tld) for tld in common_tlds) else 0
            
            # Path and query features
            features['has_query'] = 1 if query else 0
            features['query_length'] = len(query)
            
            return features
            
        except Exception as e:
            print(f"Error extracting features from {url}: {e}")
            return {}
    
    def train_models(self):
        """Train both supervised and unsupervised models"""
        print("🤖 Training advanced ML models...")
        
        # Get dataset
        urls, labels = self.download_datasets()
        
        # Extract features
        print("🔍 Extracting features...")
        feature_list = []
        valid_urls = []
        valid_labels = []
        
        for i, url in enumerate(urls):
            features = self.extract_features(url)
            if features:
                feature_list.append(features)
                valid_urls.append(url)
                valid_labels.append(labels[i])
        
        # Convert to DataFrame
        df = pd.DataFrame(feature_list)
        df = df.fillna(0)
        
        # Store feature names
        self.feature_names = df.columns.tolist()
        
        # Prepare data
        X = df.values
        y = np.array(valid_labels)
        
        # Scale features
        self.scaler = StandardScaler()
        X_scaled = self.scaler.fit_transform(X)
        
        # Split data
        X_train, X_test, y_train, y_test = train_test_split(
            X_scaled, y, test_size=0.2, random_state=42, stratify=y
        )
        
        # Train supervised model (Random Forest)
        print("📚 Training supervised model...")
        self.supervised_model = RandomForestClassifier(
            n_estimators=200,
            max_depth=10,
            random_state=42,
            class_weight='balanced'
        )
        self.supervised_model.fit(X_train, y_train)
        
        # Evaluate supervised model
        y_pred = self.supervised_model.predict(X_test)
        accuracy = accuracy_score(y_test, y_pred)
        print(f"✅ Supervised Model Accuracy: {accuracy:.3f}")
        print("\nClassification Report:")
        print(classification_report(y_test, y_pred, target_names=['Legitimate', 'Phishing']))
        
        # Train unsupervised model (Isolation Forest for anomaly detection)
        print("🔮 Training unsupervised model...")
        legitimate_data = X_scaled[y == 0]  # Train only on legitimate URLs
        self.unsupervised_model = IsolationForest(
            contamination=0.1,
            random_state=42,
            n_estimators=100
        )
        self.unsupervised_model.fit(legitimate_data)
        
        # Train URL text vectorizer for additional features
        print("📝 Training text vectorizer...")
        self.tfidf_vectorizer = TfidfVectorizer(
            max_features=1000,
            ngram_range=(1, 3),
            analyzer='char'
        )
        self.tfidf_vectorizer.fit(valid_urls)
        
        print("✅ Model training completed!")
        
        # Save models
        self.save_models()
        
        return accuracy
    
    def predict(self, url, context=""):
        """Make prediction using ensemble of models"""
        if not self.supervised_model:
            return {"is_malicious": False, "confidence": 0.5, "risk_factors": ["Models not trained"]}
        
        try:
            # Extract features
            features = self.extract_features(url)
            if not features:
                return {"is_malicious": True, "confidence": 0.8, "risk_factors": ["URL parsing failed"]}
            
            # Ensure all expected features are present
            feature_vector = []
            for feature_name in self.feature_names:
                feature_vector.append(features.get(feature_name, 0))
            
            # Scale features
            X = np.array(feature_vector).reshape(1, -1)
            X_scaled = self.scaler.transform(X)
            
            # Supervised prediction
            supervised_prob = self.supervised_model.predict_proba(X_scaled)[0]
            supervised_confidence = max(supervised_prob)
            supervised_prediction = supervised_prob[1] > 0.5  # Phishing probability
            
            # Unsupervised prediction (anomaly detection)
            unsupervised_score = self.unsupervised_model.decision_function(X_scaled)[0]
            unsupervised_prediction = unsupervised_score < 0  # Negative score = anomaly
            
            # Text-based features
            text_features = self.tfidf_vectorizer.transform([url])
            
            # Ensemble prediction with legitimate domain override
            if features.get('is_legitimate_domain', 0) == 1:
                # Override for known legitimate domains
                final_prediction = False
                final_confidence = 0.95
            elif supervised_prediction and unsupervised_prediction:
                final_prediction = True
                final_confidence = min(0.95, supervised_confidence * 1.2)
            elif supervised_prediction or unsupervised_prediction:
                final_prediction = True
                final_confidence = supervised_confidence
            else:
                final_prediction = False
                final_confidence = 1 - supervised_confidence
            
            # Generate risk factors
            risk_factors = []
            if features.get('has_urgent', 0):
                risk_factors.append("Urgency manipulation tactics")
            if features.get('has_verify', 0) or features.get('has_confirm', 0):
                risk_factors.append("Account verification request")
            if features.get('has_char_replacement', 0):
                risk_factors.append("Character replacement in domain")
            if features.get('has_ip', 0):
                risk_factors.append("IP address instead of domain")
            if features.get('url_length', 0) > 100:
                risk_factors.append("Unusually long URL")
            if not features.get('is_https', 0):
                risk_factors.append("Insecure HTTP connection")
            if features.get('subdomain_count', 0) > 3:
                risk_factors.append("Excessive subdomains")
            
            if not risk_factors:
                if final_prediction:
                    risk_factors = ["Suspicious URL patterns detected"]
                else:
                    risk_factors = ["Standard security verification"]
            
            return {
                "is_malicious": final_prediction,
                "confidence": final_confidence,
                "risk_factors": risk_factors
            }
            
        except Exception as e:
            print(f"Error in prediction: {e}")
            return {"is_malicious": True, "confidence": 0.7, "risk_factors": ["Analysis error occurred"]}
    
    def save_models(self):
        """Save trained models"""
        models_dir = "models/trained"
        os.makedirs(models_dir, exist_ok=True)
        
        joblib.dump(self.supervised_model, f"{models_dir}/supervised_model_v2.joblib")
        joblib.dump(self.unsupervised_model, f"{models_dir}/unsupervised_model.joblib")
        joblib.dump(self.tfidf_vectorizer, f"{models_dir}/tfidf_vectorizer_v2.joblib")
        joblib.dump(self.scaler, f"{models_dir}/feature_scaler_v2.joblib")
        
        # Save metadata
        metadata = {
            "feature_names": self.feature_names,
            "model_version": "2.0",
            "training_date": pd.Timestamp.now().isoformat()
        }
        
        with open(f"{models_dir}/metadata_v2.json", "w") as f:
            import json
            json.dump(metadata, f, indent=2)
        
        print("💾 Models saved successfully!")
    
    def load_models(self):
        """Load trained models"""
        models_dir = "models/trained"
        
        try:
            self.supervised_model = joblib.load(f"{models_dir}/supervised_model_v2.joblib")
            self.unsupervised_model = joblib.load(f"{models_dir}/unsupervised_model.joblib")
            self.tfidf_vectorizer = joblib.load(f"{models_dir}/tfidf_vectorizer_v2.joblib")
            self.scaler = joblib.load(f"{models_dir}/feature_scaler_v2.joblib")
            
            with open(f"{models_dir}/metadata_v2.json", "r") as f:
                import json
                metadata = json.load(f)
                self.feature_names = metadata["feature_names"]
            
            print("📂 Advanced models loaded successfully!")
            return True
            
        except Exception as e:
            print(f"❌ Error loading models: {e}")
            return False

if __name__ == "__main__":
    # Train the advanced model
    detector = AdvancedURLDetector()
    accuracy = detector.train_models()
    
    print(f"\n🎯 Final Model Accuracy: {accuracy:.1%}")
    
    # Test with some examples
    test_urls = [
        "https://www.apple.com/support",
        "https://www.amazon.com/account",
        "http://urgent-apple-verify.com/suspended",
        "http://paypa1-alert.net/account",
        "https://www.google.com/search",
        "http://fake-banking-security.com/urgent"
    ]
    
    print("\n🧪 Testing predictions:")
    for url in test_urls:
        result = detector.predict(url)
        status = "🚨 MALICIOUS" if result["is_malicious"] else "✅ SAFE"
        print(f"{status} | {result['confidence']:.1%} | {url}")