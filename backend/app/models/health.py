from sqlalchemy import Column, Float, ForeignKey, Date, Integer
from sqlalchemy.dialects.postgresql import UUID
from sqlalchemy.orm import relationship
import uuid
from app.db.base_class import Base

class WaterLog(Base):
    __tablename__ = "water_logs"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    amount_ml = Column(Integer, nullable=False)
    date = Column(Date, nullable=False)

class SleepLog(Base):
    __tablename__ = "sleep_logs"
    id = Column(UUID(as_uuid=True), primary_key=True, default=uuid.uuid4)
    user_id = Column(UUID(as_uuid=True), ForeignKey("users.id", ondelete="CASCADE"), nullable=False)
    hours = Column(Float, nullable=False)
    quality_score = Column(Integer) # 1-10
    date = Column(Date, nullable=False)
