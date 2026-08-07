from typing import Optional, List
from pydantic import BaseModel
from uuid import UUID

class FoodBase(BaseModel):
    name: str
    barcode: Optional[str] = None
    calories: float
    protein: float
    carbs: float
    fats: float
    serving_size: str
    fiber: float = 0.0
    sugar: float = 0.0
    sodium: float = 0.0
    potassium: float = 0.0

class FoodCreate(FoodBase):
    pass

class FoodUpdate(FoodBase):
    name: Optional[str] = None
    calories: Optional[float] = None

class FoodSchema(FoodBase):
    id: UUID

    class Config:
        from_attributes = True
