from sqlalchemy import Column, Float, ForeignKey, Date, Integer
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import relationship
import uuid
from app.db.base_class import Base

class UserGoal(Base):
    __tablename__ = "user_goals"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), unique=True, nullable=False)

    target_calories = Column(Integer)
    target_protein_grams = Column(Float)
    target_carbs_grams = Column(Float)
    target_fats_grams = Column(Float)
    target_weight = Column(Float)
    target_weight_date = Column(Date)
