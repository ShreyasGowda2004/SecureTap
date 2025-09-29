import json
import sqlite3
from datetime import datetime
from typing import Dict, Any
import uuid
import logging

logger = logging.getLogger(__name__)

class FeedbackHandler:
    def __init__(self, db_path: str = "feedback.db"):
        self.db_path = db_path
        self._init_database()
    
    def _init_database(self):
        """Initialize SQLite database for feedback storage"""
        try:
            conn = sqlite3.connect(self.db_path)
            cursor = conn.cursor()
            
            cursor.execute('''
                CREATE TABLE IF NOT EXISTS feedback (
                    id TEXT PRIMARY KEY,
                    url TEXT NOT NULL,
                    predicted_label TEXT NOT NULL,
                    actual_label TEXT NOT NULL,
                    user_id TEXT,
                    additional_info TEXT,
                    timestamp TEXT NOT NULL,
                    processed BOOLEAN DEFAULT FALSE
                )
            ''')
            
            conn.commit()
            conn.close()
            logger.info("Feedback database initialized")
            
        except Exception as e:
            logger.error(f"Failed to initialize database: {e}")
            raise
    
    def store_feedback(self, url: str, predicted_label: str, actual_label: str,
                      user_id: str = "anonymous", additional_info: str = "") -> str:
        """Store user feedback in database"""
        feedback_id = str(uuid.uuid4())
        timestamp = datetime.now().isoformat()
        
        try:
            conn = sqlite3.connect(self.db_path)
            cursor = conn.cursor()
            
            cursor.execute('''
                INSERT INTO feedback 
                (id, url, predicted_label, actual_label, user_id, additional_info, timestamp)
                VALUES (?, ?, ?, ?, ?, ?, ?)
            ''', (feedback_id, url, predicted_label, actual_label, user_id, additional_info, timestamp))
            
            conn.commit()
            conn.close()
            
            logger.info(f"Feedback stored with ID: {feedback_id}")
            return feedback_id
            
        except Exception as e:
            logger.error(f"Failed to store feedback: {e}")
            raise
    
    def get_unprocessed_feedback(self) -> list:
        """Get all unprocessed feedback for model retraining"""
        try:
            conn = sqlite3.connect(self.db_path)
            cursor = conn.cursor()
            
            cursor.execute('''
                SELECT * FROM feedback WHERE processed = FALSE
            ''')
            
            feedback = cursor.fetchall()
            conn.close()
            
            return feedback
            
        except Exception as e:
            logger.error(f"Failed to get feedback: {e}")
            return []
    
    def mark_feedback_processed(self, feedback_ids: list):
        """Mark feedback as processed"""
        try:
            conn = sqlite3.connect(self.db_path)
            cursor = conn.cursor()
            
            placeholders = ','.join(['?' for _ in feedback_ids])
            cursor.execute(f'''
                UPDATE feedback SET processed = TRUE 
                WHERE id IN ({placeholders})
            ''', feedback_ids)
            
            conn.commit()
            conn.close()
            
            logger.info(f"Marked {len(feedback_ids)} feedback entries as processed")
            
        except Exception as e:
            logger.error(f"Failed to mark feedback as processed: {e}")
            raise
    
    def get_feedback_stats(self) -> Dict[str, Any]:
        """Get feedback statistics"""
        try:
            conn = sqlite3.connect(self.db_path)
            cursor = conn.cursor()
            
            # Total feedback count
            cursor.execute('SELECT COUNT(*) FROM feedback')
            total_count = cursor.fetchone()[0]
            
            # Processed vs unprocessed
            cursor.execute('SELECT COUNT(*) FROM feedback WHERE processed = TRUE')
            processed_count = cursor.fetchone()[0]
            
            # Label distribution
            cursor.execute('''
                SELECT actual_label, COUNT(*) 
                FROM feedback 
                GROUP BY actual_label
            ''')
            label_distribution = dict(cursor.fetchall())
            
            # Accuracy by prediction
            cursor.execute('''
                SELECT 
                    SUM(CASE WHEN predicted_label = actual_label THEN 1 ELSE 0 END) as correct,
                    COUNT(*) as total
                FROM feedback
            ''')
            correct, total = cursor.fetchone()
            accuracy = (correct / total) if total > 0 else 0
            
            conn.close()
            
            return {
                "total_feedback": total_count,
                "processed_feedback": processed_count,
                "unprocessed_feedback": total_count - processed_count,
                "label_distribution": label_distribution,
                "accuracy": accuracy,
                "last_updated": datetime.now().isoformat()
            }
            
        except Exception as e:
            logger.error(f"Failed to get feedback stats: {e}")
            return {"error": str(e)}