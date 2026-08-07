from typing import List, Optional
from pydantic import BaseModel
from uuid import UUID
from datetime import datetime

class MealEntryBase(BaseModel):
    food_id: Optional[UUID] = None
    recipe_id: Optional[UUID] = None
    servings: float = 1.0
    calories: float
    protein: float
    carbs: float
    fats: float
    fiber: float = 0.0
    sugar: float = 0.0
    sodium: float = 0.0

class MealEntryCreate(MealEntryBase):
    pass

class MealEntry(MealEntryBase):
    id: UUID
    class Config:
        from_attributes = True

class MealLogBase(BaseModel):
    meal_type: str # Breakfast, Lunch, Dinner, Snack
    logged_at: Optional[datetime] = None

class MealLogCreate(MealLogBase):
    entries: List[MealEntryCreate]

class MealLog(MealLogBase):
    id: UUID
    user_id: UUID
    entries: List[MealEntry]
    class Config:
        from_attributes = True

class DailyNutritionSummary(BaseModel):
    date: str
    total_calories: float
    total_protein: float
    total_carbs: float
    total_fats: float
    total_fiber: float
