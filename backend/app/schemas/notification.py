from typing import Optional
from pydantic import BaseModel
from uuid import UUID
from datetime import datetime

class NotificationTokenCreate(BaseModel):
    token: str
    device_type: str = "android"

class NotificationBase(BaseModel):
    title: str
    message: str
    notification_type: str

class NotificationSchema(NotificationBase):
    id: UUID
    is_read: bool
    created_at: datetime
    class Config:
        from_attributes = True

class PushPayload(BaseModel):
    title: str
    body: str
    data: Optional[dict] = None
