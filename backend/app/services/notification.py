import logging
from typing import List
from sqlalchemy.orm import Session
from app.models.notification import Notification, NotificationToken
from app.schemas.notification import PushPayload

logger = logging.getLogger(__name__)

class NotificationService:
    def __init__(self, db: Session):
        self.db = db

    def send_to_user(self, user_id: str, payload: PushPayload):
        """Send push notification to all devices of a user."""
        # 1. Store in notification history
        db_note = Notification(
            user_id=user_id,
            title=payload.title,
            message=payload.body,
            notification_type="info"
        )
        self.db.add(db_note)
        self.db.commit()

        # 2. Fetch device tokens
        tokens = self.db.query(NotificationToken).filter(NotificationToken.user_id == user_id).all()
        token_list = [t.token for t in tokens]

        if not token_list:
            logger.info(f"No tokens found for user {user_id}")
            return

        # 3. Logic to call FCM API (e.g., using firebase-admin SDK)
        # Placeholder for SDK call
        logger.info(f"Sending push to user {user_id} on {len(token_list)} devices: {payload.title}")

    def announce_to_all(self, payload: PushPayload):
        """Send announcement to all registered tokens."""
        # This could be intensive for large user bases, usually handled via FCM Topics
        logger.info(f"Broadcasting announcement: {payload.title}")
