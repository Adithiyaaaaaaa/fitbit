from typing import Any, List
from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy.orm import Session
from app.api import deps
from app.models.user import User
from app.models.notification import Notification, NotificationToken
from app.schemas.notification import NotificationSchema, NotificationTokenCreate

router = APIRouter()

@router.post("/register-token")
def register_token(
    *,
    db: Session = Depends(deps.get_db),
    token_in: NotificationTokenCreate,
    current_user: User = Depends(deps.get_current_active_user),
) -> Any:
    """Register device token for push notifications."""
    existing = db.query(NotificationToken).filter(NotificationToken.token == token_in.token).first()
    if existing:
        existing.user_id = current_user.id
    else:
        db_obj = NotificationToken(
            user_id=current_user.id,
            token=token_in.token,
            device_type=token_in.device_type
        )
        db.add(db_obj)
    db.commit()
    return {"msg": "Token registered"}

@router.get("/", response_model=List[NotificationSchema])
def get_notifications(
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_user),
    skip: int = 0,
    limit: int = 50
) -> Any:
    """Fetch notification history for the current user."""
    return db.query(Notification).filter(Notification.user_id == current_user.id).order_by(Notification.created_at.desc()).offset(skip).limit(limit).all()

@router.patch("/{id}/read")
def mark_as_read(
    id: str,
    db: Session = Depends(deps.get_db),
    current_user: User = Depends(deps.get_current_active_user),
) -> Any:
    notification = db.query(Notification).filter(Notification.id == id, Notification.user_id == current_user.id).first()
    if not notification:
        raise HTTPException(status_code=404, detail="Notification not found")
    notification.is_read = True
    db.commit()
    return {"msg": "Marked as read"}
