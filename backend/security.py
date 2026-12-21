import base64
import hashlib
import hmac
import os
import secrets
from datetime import datetime, timedelta, timezone

import jwt


PASSWORD_ROUNDS = 310_000
TOKEN_LIFETIME = timedelta(hours=8)


def ensure_jwt_secret() -> str:
    secret = os.getenv("JWT_SECRET_KEY", "")
    if len(secret.encode("utf-8")) < 32:
        raise RuntimeError("JWT_SECRET_KEY must contain at least 32 bytes.")
    return secret


def hash_password(password: str) -> str:
    salt = secrets.token_bytes(16)
    digest = hashlib.pbkdf2_hmac("sha256", password.encode("utf-8"), salt, PASSWORD_ROUNDS)
    return f"{PASSWORD_ROUNDS}${base64.urlsafe_b64encode(salt).decode()}${base64.urlsafe_b64encode(digest).decode()}"


def verify_password(password: str, stored_hash: str) -> bool:
    try:
        rounds_text, salt_text, digest_text = stored_hash.split("$", 2)
        rounds = int(rounds_text)
        salt = base64.urlsafe_b64decode(salt_text)
        expected = base64.urlsafe_b64decode(digest_text)
    except (ValueError, TypeError):
        return False
    if rounds < 100_000 or rounds > 1_000_000 or len(salt) != 16 or len(expected) != 32:
        return False
    actual = hashlib.pbkdf2_hmac("sha256", password.encode("utf-8"), salt, rounds)
    return hmac.compare_digest(actual, expected)


def digest_invitation_token(token: str) -> str:
    return hashlib.sha256(token.encode("utf-8")).hexdigest()


def create_media_access_signature(asset_id: str, company_id: int) -> str:
    message = f"media:{company_id}:{asset_id}".encode("utf-8")
    return hmac.new(ensure_jwt_secret().encode("utf-8"), message, hashlib.sha256).hexdigest()


def verify_media_access_signature(asset_id: str, company_id: int, signature: str) -> bool:
    try:
        expected = create_media_access_signature(asset_id, company_id)
    except RuntimeError:
        return False
    return hmac.compare_digest(expected, signature)


def create_access_token(user_id: int, company_id: int, role: str) -> str:
    secret = ensure_jwt_secret()
    expires_at = datetime.now(timezone.utc) + TOKEN_LIFETIME
    return jwt.encode(
        {"sub": str(user_id), "company_id": company_id, "role": role, "exp": expires_at},
        secret,
        algorithm="HS256",
    )


def decode_access_token(token: str) -> dict:
    secret = ensure_jwt_secret()
    return jwt.decode(token, secret, algorithms=["HS256"])
