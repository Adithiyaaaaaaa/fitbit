from typing import Optional, List
from pydantic import BaseModel, EmailStr
from uuid import UUID
from datetime import date

class UserGoalBase(BaseModel):
    target_calories: Optional[int] = None
    target_protein_grams: Optional[float] = None
    target_carbs_grams: Optional[float] = None
    target_fats_grams: Optional[float] = None
    target_weight: Optional[float] = None
    target_weight_date: Optional[date] = None

class UserGoalUpdate(UserGoalBase):
    pass

class UserGoalSchema(UserGoalBase):
    user_id: UUID

    class Config:
        from_attributes = True

class UserAdminUpdate(BaseModel):
    first_name: Optional[str] = None
    last_name: Optional[str] = None
    email: Optional[EmailStr] = None
    is_active: Optional[bool] = None
    is_superuser: Optional[bool] = None
    password: Optional[str] = None

class UserManagementView(BaseModel):
    id: UUID
    email: EmailStr
    first_name: Optional[str]
    last_name: Optional[str]
    is_active: bool
    is_superuser: bool
    goals: Optional[UserGoalSchema] = None

    class Config:
        from_attributes = True
