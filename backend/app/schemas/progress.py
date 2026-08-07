from typing import List, Optional
from pydantic import BaseModel
from uuid import UUID
from datetime import datetime

class WeightLogBase(BaseModel):
    weight: float
    body_fat_percentage: Optional[float] = None

class WeightLogCreate(WeightLogBase):
    pass

class WeightLogSchema(WeightLogBase):
    id: UUID
    logged_at: datetime
    class Config:
        from_attributes = True

class MeasurementBase(BaseModel):
    neck: Optional[float] = None
    chest: Optional[float] = None
    waist: Optional[float] = None
    hips: Optional[float] = None
    biceps_left: Optional[float] = None
    biceps_right: Optional[float] = None
    thigh_left: Optional[float] = None
    thigh_right: Optional[float] = None

class MeasurementCreate(MeasurementBase):
    pass

class MeasurementSchema(MeasurementBase):
    id: UUID
    logged_at: datetime
    class Config:
        from_attributes = True

class ProgressPhotoSchema(BaseModel):
    id: UUID
    photo_url: str
    photo_type: str
    logged_at: datetime
    class Config:
        from_attributes = True

class AchievementSchema(BaseModel):
    id: UUID
    name: str
    description: str
    icon_url: str
    earned_at: Optional[datetime] = None
    class Config:
        from_attributes = True

class DashboardAnalytics(BaseModel):
    weight_history: List[WeightLogSchema]
    workout_frequency: List[dict] # {date, count}
    calories_consumed: List[dict] # {date, value}
    earned_achievements: List[AchievementSchema]
    bmi: float
