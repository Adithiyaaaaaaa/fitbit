from typing import List, Optional
from pydantic import BaseModel
from datetime import datetime
from uuid import UUID

class StatCard(BaseModel):
    label: str
    value: str
    trend: Optional[float] = None # Percentage change

class AdminDashboardStats(BaseModel):
    cards: List[StatCard]
    user_growth: List[dict] # {date, count}
    popular_exercises: List[dict] # {name, count}

class UserAdminView(BaseModel):
    id: UUID
    email: str
    first_name: Optional[str]
    last_name: Optional[str]
    is_active: bool
    is_superuser: bool
    created_at: Optional[datetime] = None

    class Config:
        from_attributes = True

class AdminActivityLog(BaseModel):
    id: UUID
    action: str
    admin_id: UUID
    target_id: Optional[UUID]
    timestamp: datetime
