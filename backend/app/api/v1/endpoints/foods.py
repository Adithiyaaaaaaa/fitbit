from typing import Any, List, Optional
from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session
from sqlalchemy import or_
from app.api import deps
from app.models.library import Food
from app.schemas.food import FoodSchema

router = APIRouter()

@router.get("/", response_model=List[FoodSchema])
def read_foods(
    db: Session = Depends(deps.get_db),
    skip: int = 0,
    limit: int = 100,
    search: Optional[str] = None,
    barcode: Optional[str] = None
) -> Any:
    """
    Search for foods by name or barcode.
    """
    query = db.query(Food)
    if barcode:
        return query.filter(Food.barcode == barcode).all()
    if search:
        query = query.filter(Food.name.ilike(f"%{search}%"))

    return query.offset(skip).limit(limit).all()

@router.get("/{id}", response_model=FoodSchema)
def read_food(
    id: str,
    db: Session = Depends(deps.get_db)
) -> Any:
    food = db.query(Food).filter(Food.id == id).first()
    if not food:
        raise HTTPException(status_code=404, detail="Food not found")
    return food
