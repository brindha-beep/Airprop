import json
from datetime import datetime
from typing import Any, Literal

from pydantic import BaseModel, ConfigDict, EmailStr, Field, field_validator


class CompanyProfileInput(BaseModel):
    model_config = ConfigDict(extra="allow")

    company_name: str = Field(min_length=1, max_length=200)


class RegisterInput(BaseModel):
    email: EmailStr
    password: str = Field(min_length=8, max_length=256)
    full_name: str = Field(min_length=1, max_length=200)
    company_profile: CompanyProfileInput


class LoginInput(BaseModel):
    email: EmailStr
    password: str = Field(min_length=1, max_length=256)


class UserOutput(BaseModel):
    id: int
    company_id: int
    email: EmailStr
    full_name: str
    role: str


class TokenOutput(BaseModel):
    access_token: str
    token_type: str = "bearer"
    user: UserOutput


class ProfileInput(BaseModel):
    profile_data: dict[str, Any]

    @field_validator("profile_data")
    @classmethod
    def limit_profile_payload_size(cls, value: dict[str, Any]) -> dict[str, Any]:
        if len(json.dumps(value, separators=(",", ":"), ensure_ascii=False).encode("utf-8")) > 256 * 1024:
            raise ValueError("profile_data must be 256 KiB or smaller.")
        return value


class ProfileOutput(BaseModel):
    profile_type: str
    external_id: str
    profile_data: dict[str, Any]


class MediaOutput(BaseModel):
    asset_id: str
    url: str
    content_type: str
    original_name: str


EmployeeRole = Literal["manager", "agent", "employee"]


class TeamInvitationInput(BaseModel):
    email: EmailStr
    full_name: str = Field(min_length=1, max_length=200)
    department: str = Field(min_length=1, max_length=100)
    role: EmployeeRole = "employee"
    manager_name: str = Field(default="", max_length=200)


class TeamInvitationOutput(BaseModel):
    id: str
    email: EmailStr
    full_name: str
    department: str
    role: str
    status: str
    expires_at: datetime
    invite_token: str | None = None


class EmployeeOutput(BaseModel):
    id: int
    employee_code: str
    full_name: str
    email: EmailStr
    phone: str
    department: str
    role: str
    manager_id: int | None
    photo_uri: str
    status: str
    created_at: datetime


class EmployeeUpdateInput(BaseModel):
    full_name: str = Field(min_length=1, max_length=200)
    phone: str = Field(default="", max_length=40)
    department: str = Field(min_length=1, max_length=100)
    role: EmployeeRole
    manager_id: int | None = None
    photo_uri: str = Field(default="", max_length=2048)
    status: Literal["Active", "Inactive", "Invited"] = "Active"


class TeamInvitationAcceptInput(BaseModel):
    invitation_id: str = Field(min_length=32, max_length=32)
    invite_token: str = Field(min_length=32, max_length=128)
    password: str = Field(min_length=8, max_length=256)
