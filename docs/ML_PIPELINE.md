# ML Model Training Pipeline

This document describes the machine learning pipeline used for URL security analysis in the SMS Security system.

## Overview

The system uses a hybrid approach combining:
1. **Supervised Learning**: Random Forest classifier for phishing detection
2. **Unsupervised Learning**: Isolation Forest for anomaly detection

## Model Architecture

### Supervised Classification Model

**Algorithm**: Random Forest Classifier
- **Purpose**: Classify URLs as Safe (0) or Phishing (1)
- **Features**: 20+ engineered features from URL structure
- **Training**: Balanced dataset with synthetic phishing and legitimate URLs

**Key Features Extracted**:
- URL length and structure metrics
- Domain and TLD analysis
- Protocol and security indicators
- Suspicious keyword detection
- Character frequency analysis

### Unsupervised Anomaly Detection

**Algorithm**: Isolation Forest
- **Purpose**: Detect anomalous URLs that don't fit normal patterns
- **Training**: Only on legitimate URLs (unsupervised)
- **Output**: Anomaly score (lower = more anomalous)

## Feature Engineering

### URL Structure Features

```python
features = {
    'url_length': len(url),
    'domain_length': len(parsed.netloc),
    'path_length': len(parsed.path),
    'query_length': len(parsed.query),
    'dot_count': url.count('.'),
    'slash_count': url.count('/'),
    'hyphen_count': url.count('-'),
    'is_https': 1 if parsed.scheme == 'https' else 0,
}
```

### Security Indicators

- **IP Address Detection**: URLs using IP addresses instead of domains
- **Suspicious TLDs**: Known suspicious top-level domains (.tk, .ml, .ga)
- **Suspicious Keywords**: Common phishing terms (secure, verify, urgent, etc.)
- **Port Usage**: Non-standard ports in URLs

### Statistical Features

- **Character Ratios**: Proportion of digits, special characters
- **Subdomain Count**: Number of subdomains
- **URL Entropy**: Information entropy of URL string

## Training Process

### Data Generation

Since real phishing datasets may be limited, the system generates synthetic training data:

```python
# Safe URL patterns
safe_domains = ["google.com", "github.com", "stackoverflow.com", ...]

# Phishing URL patterns  
phishing_patterns = ["secure-bank-update.tk", "paypal-verify.ml", ...]
```

### Training Pipeline

1. **Data Generation**: Create balanced dataset (50% safe, 50% phishing)
2. **Feature Extraction**: Extract engineered features from URLs
3. **Data Splitting**: 80% training, 20% testing
4. **Feature Scaling**: StandardScaler for numerical features
5. **Model Training**: 
   - Random Forest on labeled data
   - Isolation Forest on safe URLs only
6. **Model Evaluation**: Classification metrics and cross-validation
7. **Model Persistence**: Save models using joblib

### Training Command

```bash
cd ml-backend
python train_models.py
```

## Model Evaluation

### Classification Metrics

- **Accuracy**: Overall prediction accuracy
- **Precision**: True positives / (True positives + False positives)
- **Recall**: True positives / (True positives + False negatives)
- **F1-Score**: Harmonic mean of precision and recall
- **ROC AUC**: Area under ROC curve

### Cross-Validation

5-fold cross-validation is used to ensure model generalization:

```python
cv_scores = cross_val_score(model, X_train, y_train, cv=5)
print(f"CV Accuracy: {cv_scores.mean():.3f} (+/- {cv_scores.std() * 2:.3f})")
```

## Prediction Pipeline

### Risk Level Determination

URLs are classified into three risk levels:

```python
def determine_risk_level(combined_score):
    if combined_score > 0.7:
        return "Phishing"
    elif combined_score > 0.4:
        return "Suspicious"  
    else:
        return "Safe"
```

### Score Combination

The final risk score combines both models:

```python
combined_score = (supervised_score * 0.7) + ((1 - anomaly_score) * 0.3)
```

**Rationale**:
- 70% weight to supervised model (trained on labeled data)
- 30% weight to anomaly detection (catches novel patterns)

## Model Retraining

### Feedback Integration

User feedback is collected and used for continuous improvement:

1. **Feedback Collection**: Users can report false positives/negatives
2. **Data Storage**: Feedback stored in SQLite database
3. **Batch Retraining**: Periodic retraining with feedback data
4. **Model Update**: Hot-swap updated models without downtime

### Retraining Trigger

```python
# Automatic retraining conditions
if feedback_count > RETRAIN_THRESHOLD:
    retrain_models()

# Manual retraining
POST /models/retrain
```

## Performance Optimization

### Model Efficiency

- **Feature Selection**: Use only most important features
- **Model Compression**: Reduce Random Forest tree count if needed
- **Batch Prediction**: Process multiple URLs together
- **Caching**: Cache predictions for recently analyzed URLs

### Resource Usage

- **Memory**: ~100MB for loaded models
- **CPU**: Single prediction < 10ms
- **Training Time**: ~2-5 minutes for 10K samples

## Monitoring and Maintenance

### Model Drift Detection

Monitor for degrading performance:
- Track prediction accuracy over time
- Monitor feedback patterns
- Alert on unusual error rates

### Feature Importance Analysis

Regular analysis of feature importance:

```python
feature_importance = model.feature_importances_
for i, importance in enumerate(feature_importance):
    print(f"Feature {i}: {importance:.4f}")
```

### A/B Testing

For model updates:
1. Deploy new model alongside existing model
2. Route traffic to both models
3. Compare performance metrics
4. Gradually increase traffic to better model

## Future Improvements

### Advanced Features

- **Content Analysis**: Analyze linked page content when accessible
- **Network Features**: DNS resolution patterns, hosting provider analysis
- **Temporal Features**: URL age, registration date analysis
- **Social Features**: URL sharing patterns, reputation scores

### Deep Learning Integration

- **Neural Networks**: LSTM/GRU for sequence analysis of URL structure
- **Embeddings**: Learn URL embeddings for similarity analysis
- **Transfer Learning**: Use pre-trained language models for URL analysis

### Real-time Updates

- **Online Learning**: Continuously update models with new data
- **Ensemble Methods**: Combine multiple model approaches
- **Confidence Intervals**: Provide uncertainty estimates with predictions