from fastapi.testclient import TestClient
from sqlalchemy.orm import Session
from app.core.config import settings
from app.core import security
from app.models.user import User

def test_login_success(client: TestClient, db: Session):
    email = "test@example.com"
    password = "testpassword"
    hashed_password = security.get_password_hash(password)
    user = User(email=email, hashed_password=hashed_password, is_active=True)
    db.add(user)
    db.commit()

    response = client.post(
        f"{settings.API_V1_STR}/auth/login",
        data={"username": email, "password": password},
    )
    assert response.status_code == 200
    tokens = response.json()
    assert "access_token" in tokens
    assert "refresh_token" in tokens
    assert tokens["token_type"] == "bearer"

def test_login_invalid_credentials(client: TestClient):
    response = client.post(
        f"{settings.API_V1_STR}/auth/login",
        data={"username": "wrong@example.com", "password": "wrongpassword"},
    )
    assert response.status_code == 400
    assert response.json()["detail"] == "Incorrect email or password"
