from typing import List, Optional
from pydantic import BaseModel
from uuid import UUID
from app.schemas.food import FoodSchema

class RecipeIngredientSchema(BaseModel):
    food: FoodSchema
    quantity_display: str

    class Config:
        from_attributes = True

class RecipeList(BaseModel):
    id: UUID
    name: str
    image_url: Optional[str] = None
    prep_time_minutes: Optional[int] = None
    category_name: Optional[str] = None

    class Config:
        from_attributes = True

class RecipeDetail(RecipeList):
    description: Optional[str] = None
    instructions: str # JSON or Markdown
    cook_time_minutes: Optional[int] = None
    servings: int
    ingredients: List[RecipeIngredientSchema] = []

    class Config:
        from_attributes = True
