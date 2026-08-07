from sqlalchemy import Column, String, Float, ForeignKey, DateTime, Integer
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import relationship
from sqlalchemy.sql import func
import uuid
from datetime import datetime
from app.db.base_class import Base

class MealLog(Base):
    __tablename__ = "meal_logs"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    meal_type = Column(String, nullable=False) # Breakfast, Lunch, Dinner, Snack
    logged_at = Column(DateTime(timezone=True), server_default=func.now())

    entries = relationship("MealEntry", back_populates="meal_log", cascade="all, delete-orphan")

class MealEntry(Base):
    __tablename__ = "meal_entries"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    meal_log_id = Column(UUID(as_uuid=True), ForeignKey("meal_logs.id", ondelete="CASCADE"), nullable=False)
    food_id = Column(UUID(as_uuid=True), ForeignKey("foods.id", ondelete="SET NULL"), nullable=True)
    recipe_id = Column(UUID(as_uuid=True), ForeignKey("recipes.id", ondelete="SET NULL"), nullable=True)

    servings = Column(Float, default=1.0)

    # Snapshot of macros at time of logging (to handle data library changes)
    calories = Column(Float)
    protein = Column(Float)
    carbs = Column(Float)
    fats = Column(Float)
    fiber = Column(Float, default=0.0)
    sugar = Column(Float, default=0.0)
    sodium = Column(Float, default=0.0)

    meal_log = relationship("MealLog", back_populates="entries")
    food = relationship("Food")
    recipe = relationship("Recipe")
