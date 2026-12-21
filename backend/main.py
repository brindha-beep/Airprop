import uuid
import secrets
from contextlib import asynccontextmanager
from datetime import datetime, timedelta, timezone
from pathlib import Path
from typing import Annotated, AsyncIterator

import jwt
from fastapi import Depends, FastAPI, File, HTTPException, Query, Request, Response, UploadFile, status
from fastapi.responses import FileResponse
from fastapi.security import HTTPAuthorizationCredentials, HTTPBearer
from sqlalchemy import Engine, select
from sqlalchemy.exc import IntegrityError
from sqlalchemy.orm import Session, sessionmaker

from database import Base, engine, get_db
from models import Company, Employee, MediaAsset, ProfileRecord, TeamInvitation, User
from schemas import (
    CompanyProfileInput,
    EmployeeOutput,
    EmployeeUpdateInput,
    LoginInput,
    MediaOutput,
    ProfileInput,
    ProfileOutput,
    RegisterInput,
    TeamInvitationAcceptInput,
    TeamInvitationInput,
    TeamInvitationOutput,
    TokenOutput,
    UserOutput,
)
from security import (
    create_access_token,
    create_media_access_signature,
    decode_access_token,
    digest_invitation_token,
    ensure_jwt_secret,
    hash_password,
    verify_media_access_signature,
    verify_password,
)


MEDIA_DIRECTORY = Path(__file__).resolve().parent / "uploads"
MAX_IMAGE_BYTES = 20 * 1024 * 1024
ALLOWED_IMAGE_TYPES = {
    "image/jpeg": ".jpg",
    "image/png": ".png",
    "image/webp": ".webp",
    "image/gif": ".gif",
}
PROFILE_TYPES = {
    "agent",
    "channel_partner",
    "buyer",
    "seller",
    "property",
    "lead",
    "site_visit",
    "transaction",
    "follow_up",
    "property_document",
    "visit_feedback",
    "visit_follow_up",
    "branch",
    "invitation",
    "communication",
    "company_relationship",
    "commission_payout",
}
bearer_scheme = HTTPBearer(auto_error=False)


def create_app(
    *,
    database_engine: Engine | None = None,
    media_directory: Path = MEDIA_DIRECTORY,
    initialize_database: bool = False,
) -> FastAPI:
    @asynccontextmanager
    async def lifespan(_: FastAPI) -> AsyncIterator[None]:
        ensure_jwt_secret()
        if initialize_database:
            Base.metadata.create_all(bind=database_engine or engine)
        yield

    app = FastAPI(title="AirProp API", version="1.0.0", lifespan=lifespan)
    app.state.media_directory = media_directory

    if database_engine is not None:
        test_session_factory = sessionmaker(bind=database_engine, autoflush=False, autocommit=False)

        def test_db_dependency():
            db = test_session_factory()
            try:
                yield db
            finally:
                db.close()

        app.dependency_overrides[get_db] = test_db_dependency

    def current_user(
        credentials: Annotated[HTTPAuthorizationCredentials | None, Depends(bearer_scheme)],
        db: Annotated[Session, Depends(get_db)],
    ) -> User:
        if credentials is None or credentials.scheme.lower() != "bearer":
            raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Bearer token required.")
        try:
            claims = decode_access_token(credentials.credentials)
            user_id = int(claims["sub"])
            company_id = int(claims["company_id"])
        except (jwt.PyJWTError, KeyError, TypeError, ValueError, RuntimeError) as error:
            raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid or expired access token.") from error
        user = db.get(User, user_id)
        if user is None or user.company_id != company_id or not user.is_active or claims.get("role") != user.role:
            raise HTTPException(status_code=status.HTTP_401_UNAUTHORIZED, detail="Invalid access token.")
        return user

    def require_roles(*roles: str):
        def dependency(user: Annotated[User, Depends(current_user)]) -> User:
            if user.role not in roles:
                raise HTTPException(status_code=status.HTTP_403_FORBIDDEN, detail="You are not allowed to perform this action.")
            return user

        return dependency

    def media_url(request: Request, asset: MediaAsset) -> str:
        access = create_media_access_signature(asset.id, asset.company_id)
        return str(request.url_for("read_media", media_id=asset.id).include_query_params(access=access))

    def detect_image_type(content: bytes) -> str | None:
        if content.startswith(b"\xff\xd8\xff"):
            return "image/jpeg"
        if content.startswith(b"\x89PNG\r\n\x1a\n"):
            return "image/png"
        if content.startswith((b"GIF87a", b"GIF89a")):
            return "image/gif"
        if len(content) >= 12 and content[:4] == b"RIFF" and content[8:12] == b"WEBP":
            return "image/webp"
        return None

    required_record_fields = {
        "agent": ("full_name",),
        "channel_partner": ("full_name",),
        "buyer": ("full_name",),
        "seller": ("full_name",),
        "property": ("title",),
        "lead": ("full_name",),
        "site_visit": ("visit_code",),
        "transaction": ("txn_code",),
        "follow_up": ("lead_code",),
        "property_document": ("title",),
        "visit_feedback": ("overall_rating",),
        "visit_follow_up": ("title",),
        "branch": ("branch_name",),
        "invitation": ("email",),
        "communication": ("summary",),
        "company_relationship": ("company_name",),
        "commission_payout": ("txn_code",),
    }

    def validate_record(profile_type: str, data: dict) -> None:
        for field in required_record_fields[profile_type]:
            value = data.get(field)
            if not isinstance(value, str) or not value.strip():
                raise HTTPException(status_code=422, detail=f"{field} is required for {profile_type}.")


    def get_profile_record(
        db: Session,
        company_id: int,
        profile_type: str,
        external_id: str,
    ) -> ProfileRecord | None:
        return db.scalar(
            select(ProfileRecord).where(
                ProfileRecord.company_id == company_id,
                ProfileRecord.profile_type == profile_type,
                ProfileRecord.external_id == external_id,
            ),
        )

    @app.get("/health")
    def health() -> dict[str, str]:
        return {"status": "ok"}

    @app.post("/auth/register", response_model=TokenOutput, status_code=status.HTTP_201_CREATED)
    def register(payload: RegisterInput, db: Annotated[Session, Depends(get_db)]) -> TokenOutput:
        try:
            ensure_jwt_secret()
        except RuntimeError as error:
            raise HTTPException(status_code=500, detail="JWT_SECRET_KEY is not configured with at least 32 bytes.") from error
        email = str(payload.email).lower()
        if db.scalar(select(User.id).where(User.email == email)) is not None:
            raise HTTPException(status_code=409, detail="An account with this email already exists.")
        company_data = payload.company_profile.model_dump()
        company = Company(company_name=payload.company_profile.company_name.strip(), profile_data=company_data)
        db.add(company)
        db.flush()
        user = User(
            company_id=company.id,
            email=email,
            password_hash=hash_password(payload.password),
            full_name=payload.full_name.strip(),
        )
        db.add(user)
        try:
            db.commit()
        except IntegrityError as error:
            db.rollback()
            raise HTTPException(status_code=409, detail="The account could not be created because it already exists.") from error
        db.refresh(user)
        return TokenOutput(
            access_token=create_access_token(user.id, user.company_id, user.role),
            user=UserOutput(id=user.id, company_id=user.company_id, email=user.email, full_name=user.full_name, role=user.role),
        )

    @app.post("/auth/login", response_model=TokenOutput)
    def login(payload: LoginInput, db: Annotated[Session, Depends(get_db)]) -> TokenOutput:
        email = str(payload.email).lower()
        user = db.scalar(select(User).where(User.email == email))
        if user is None or not user.is_active or not verify_password(payload.password, user.password_hash):
            raise HTTPException(status_code=401, detail="Invalid email or password.")
        return TokenOutput(
            access_token=create_access_token(user.id, user.company_id, user.role),
            user=UserOutput(id=user.id, company_id=user.company_id, email=user.email, full_name=user.full_name, role=user.role),
        )

    @app.get("/auth/me", response_model=UserOutput)
    def get_me(user: Annotated[User, Depends(current_user)]) -> UserOutput:
        return UserOutput(id=user.id, company_id=user.company_id, email=user.email, full_name=user.full_name, role=user.role)

    def employee_output(employee: Employee) -> EmployeeOutput:
        return EmployeeOutput(
            id=employee.id,
            employee_code=employee.employee_code,
            full_name=employee.full_name,
            email=employee.email,
            phone=employee.phone,
            department=employee.department,
            role=employee.role,
            manager_id=employee.manager_id,
            photo_uri=employee.photo_uri,
            status=employee.status,
            created_at=employee.created_at,
        )

    def invitation_output(invitation: TeamInvitation, invite_token: str | None = None) -> TeamInvitationOutput:
        return TeamInvitationOutput(
            id=invitation.id,
            email=invitation.email,
            full_name=invitation.full_name,
            department=invitation.department,
            role=invitation.role,
            status=invitation.status,
            expires_at=invitation.expires_at,
            invite_token=invite_token,
        )

    @app.get("/team/employees", response_model=list[EmployeeOutput])
    def list_employees(
        user: Annotated[User, Depends(require_roles("company_admin", "manager"))],
        db: Annotated[Session, Depends(get_db)],
    ) -> list[EmployeeOutput]:
        employees = db.scalars(
            select(Employee)
            .where(Employee.company_id == user.company_id)
            .order_by(Employee.full_name.asc()),
        ).all()
        return [employee_output(employee) for employee in employees]

    @app.post("/team/invitations", response_model=TeamInvitationOutput, status_code=status.HTTP_201_CREATED)
    def create_team_invitation(
        payload: TeamInvitationInput,
        user: Annotated[User, Depends(require_roles("company_admin", "manager"))],
        db: Annotated[Session, Depends(get_db)],
    ) -> TeamInvitationOutput:
        if user.role == "manager" and payload.role != "employee":
            raise HTTPException(status_code=403, detail="Managers may invite employees only.")
        email = str(payload.email).lower()
        if db.scalar(select(User.id).where(User.email == email)) is not None:
            raise HTTPException(status_code=409, detail="An account with this email already exists.")
        if db.scalar(
            select(Employee.id).where(Employee.company_id == user.company_id, Employee.email == email),
        ) is not None:
            raise HTTPException(status_code=409, detail="This employee already belongs to the company.")
        invite_token = secrets.token_urlsafe(32)
        invitation = TeamInvitation(
            id=uuid.uuid4().hex,
            company_id=user.company_id,
            invited_by_id=user.id,
            email=email,
            full_name=payload.full_name.strip(),
            department=payload.department.strip(),
            role=payload.role,
            manager_name=payload.manager_name.strip(),
            token_digest=digest_invitation_token(invite_token),
            status="Pending",
            expires_at=datetime.now(timezone.utc) + timedelta(days=7),
        )
        db.add(invitation)
        try:
            db.commit()
        except IntegrityError as error:
            db.rollback()
            raise HTTPException(status_code=409, detail="The invitation could not be created.") from error
        db.refresh(invitation)
        return invitation_output(invitation, invite_token)

    @app.get("/team/invitations", response_model=list[TeamInvitationOutput])
    def list_team_invitations(
        user: Annotated[User, Depends(require_roles("company_admin", "manager"))],
        db: Annotated[Session, Depends(get_db)],
    ) -> list[TeamInvitationOutput]:
        invitations = db.scalars(
            select(TeamInvitation)
            .where(TeamInvitation.company_id == user.company_id)
            .order_by(TeamInvitation.created_at.desc()),
        ).all()
        return [invitation_output(invitation) for invitation in invitations]

    @app.post("/team/invitations/{invitation_id}/resend", response_model=TeamInvitationOutput)
    def resend_team_invitation(
        invitation_id: str,
        user: Annotated[User, Depends(require_roles("company_admin", "manager"))],
        db: Annotated[Session, Depends(get_db)],
    ) -> TeamInvitationOutput:
        invitation = db.get(TeamInvitation, invitation_id)
        if invitation is None or invitation.company_id != user.company_id:
            raise HTTPException(status_code=404, detail="Invitation was not found.")
        if invitation.status != "Pending":
            raise HTTPException(status_code=409, detail="Only pending invitations can be resent.")
        invite_token = secrets.token_urlsafe(32)
        invitation.token_digest = digest_invitation_token(invite_token)
        invitation.expires_at = datetime.now(timezone.utc) + timedelta(days=7)
        db.commit()
        db.refresh(invitation)
        return invitation_output(invitation, invite_token)

    @app.delete("/team/invitations/{invitation_id}", status_code=status.HTTP_204_NO_CONTENT)
    def cancel_team_invitation(
        invitation_id: str,
        user: Annotated[User, Depends(require_roles("company_admin", "manager"))],
        db: Annotated[Session, Depends(get_db)],
    ) -> Response:
        invitation = db.get(TeamInvitation, invitation_id)
        if invitation is None or invitation.company_id != user.company_id:
            raise HTTPException(status_code=404, detail="Invitation was not found.")
        if invitation.status == "Pending":
            invitation.status = "Cancelled"
            db.commit()
        return Response(status_code=status.HTTP_204_NO_CONTENT)

    @app.post("/team/invitations/accept", response_model=TokenOutput)
    def accept_team_invitation(
        payload: TeamInvitationAcceptInput,
        db: Annotated[Session, Depends(get_db)],
    ) -> TokenOutput:
        invitation = db.get(TeamInvitation, payload.invitation_id)
        if invitation is None or invitation.status != "Pending":
            raise HTTPException(status_code=404, detail="Valid pending invitation was not found.")
        if not secrets.compare_digest(invitation.token_digest, digest_invitation_token(payload.invite_token)):
            raise HTTPException(status_code=401, detail="Invitation token is invalid.")
        expiration = invitation.expires_at
        if expiration.tzinfo is None:
            expiration = expiration.replace(tzinfo=timezone.utc)
        if expiration <= datetime.now(timezone.utc):
            invitation.status = "Expired"
            db.commit()
            raise HTTPException(status_code=410, detail="Invitation has expired.")
        if db.scalar(select(User.id).where(User.email == invitation.email)) is not None:
            raise HTTPException(status_code=409, detail="An account with this email already exists.")
        user = User(
            company_id=invitation.company_id,
            email=invitation.email,
            password_hash=hash_password(payload.password),
            full_name=invitation.full_name,
            role=invitation.role,
        )
        db.add(user)
        db.flush()
        employee = Employee(
            company_id=invitation.company_id,
            user_id=user.id,
            employee_code=f"EMP-{uuid.uuid4().hex[:12].upper()}",
            full_name=invitation.full_name,
            email=invitation.email,
            department=invitation.department,
            role=invitation.role,
            status="Active",
        )
        invitation.status = "Accepted"
        invitation.accepted_at = datetime.now(timezone.utc)
        db.add(employee)
        try:
            db.commit()
        except IntegrityError as error:
            db.rollback()
            raise HTTPException(status_code=409, detail="The employee account could not be created.") from error
        db.refresh(user)
        return TokenOutput(
            access_token=create_access_token(user.id, user.company_id, user.role),
            user=UserOutput(id=user.id, company_id=user.company_id, email=user.email, full_name=user.full_name, role=user.role),
        )

    @app.put("/team/employees/{employee_id}", response_model=EmployeeOutput)
    def update_employee(
        employee_id: int,
        payload: EmployeeUpdateInput,
        user: Annotated[User, Depends(require_roles("company_admin", "manager"))],
        db: Annotated[Session, Depends(get_db)],
    ) -> EmployeeOutput:
        employee = db.get(Employee, employee_id)
        if employee is None or employee.company_id != user.company_id:
            raise HTTPException(status_code=404, detail="Employee was not found.")
        if employee_id == payload.manager_id:
            raise HTTPException(status_code=422, detail="An employee cannot report to themselves.")
        manager = db.get(Employee, payload.manager_id) if payload.manager_id is not None else None
        if payload.manager_id is not None and (manager is None or manager.company_id != user.company_id):
            raise HTTPException(status_code=422, detail="Manager must belong to this company.")
        employee.full_name = payload.full_name.strip()
        employee.phone = payload.phone.strip()
        employee.department = payload.department.strip()
        employee.role = payload.role
        employee.manager_id = payload.manager_id
        employee.photo_uri = payload.photo_uri
        employee.status = payload.status
        if employee.user is not None:
            employee.user.full_name = employee.full_name
            employee.user.role = employee.role
            employee.user.is_active = employee.status == "Active"
        db.commit()
        db.refresh(employee)
        return employee_output(employee)

    @app.delete("/team/employees/{employee_id}", status_code=status.HTTP_204_NO_CONTENT)
    def deactivate_employee(
        employee_id: int,
        user: Annotated[User, Depends(require_roles("company_admin"))],
        db: Annotated[Session, Depends(get_db)],
    ) -> Response:
        employee = db.get(Employee, employee_id)
        if employee is None or employee.company_id != user.company_id:
            raise HTTPException(status_code=404, detail="Employee was not found.")
        employee.status = "Inactive"
        if employee.user is not None:
            employee.user.is_active = False
        db.commit()
        return Response(status_code=status.HTTP_204_NO_CONTENT)

    @app.get("/company/profile")
    def get_company_profile(
        user: Annotated[User, Depends(current_user)],
        db: Annotated[Session, Depends(get_db)],
    ) -> dict:
        company = db.get(Company, user.company_id)
        if company is None:
            raise HTTPException(status_code=404, detail="Company profile was not found.")
        return company.profile_data

    @app.put("/company/profile")
    def update_company_profile(
        payload: CompanyProfileInput,
        user: Annotated[User, Depends(require_roles("company_admin"))],
        db: Annotated[Session, Depends(get_db)],
    ) -> dict:
        company = db.get(Company, user.company_id)
        if company is None:
            raise HTTPException(status_code=404, detail="Company profile was not found.")
        profile_data = payload.model_dump()
        if not str(profile_data.get("company_name", "")).strip():
            raise HTTPException(status_code=422, detail="company_name is required.")
        company.company_name = str(profile_data["company_name"]).strip()
        company.profile_data = profile_data
        db.commit()
        db.refresh(company)
        return company.profile_data

    @app.get("/profiles/{profile_type}", response_model=list[ProfileOutput])
    @app.get("/records/{profile_type}", response_model=list[ProfileOutput])
    def list_profiles(
        profile_type: str,
        user: Annotated[User, Depends(current_user)],
        db: Annotated[Session, Depends(get_db)],
        limit: Annotated[int, Query(ge=1, le=500)] = 100,
        offset: Annotated[int, Query(ge=0)] = 0,
    ) -> list[ProfileOutput]:
        if profile_type not in PROFILE_TYPES:
            raise HTTPException(status_code=404, detail="Unsupported profile type.")
        records = db.scalars(
            select(ProfileRecord)
            .where(ProfileRecord.company_id == user.company_id, ProfileRecord.profile_type == profile_type)
            .order_by(ProfileRecord.updated_at.desc())
            .limit(limit)
            .offset(offset),
        ).all()
        return [
            ProfileOutput(profile_type=record.profile_type, external_id=record.external_id, profile_data=record.profile_data)
            for record in records
        ]

    @app.get("/profiles/{profile_type}/{external_id}", response_model=ProfileOutput)
    @app.get("/records/{profile_type}/{external_id}", response_model=ProfileOutput)
    def read_profile(
        profile_type: str,
        external_id: str,
        user: Annotated[User, Depends(current_user)],
        db: Annotated[Session, Depends(get_db)],
    ) -> ProfileOutput:
        if profile_type not in PROFILE_TYPES:
            raise HTTPException(status_code=404, detail="Unsupported profile type.")
        record = get_profile_record(db, user.company_id, profile_type, external_id)
        if record is None:
            raise HTTPException(status_code=404, detail="Profile was not found.")
        return ProfileOutput(profile_type=record.profile_type, external_id=record.external_id, profile_data=record.profile_data)

    @app.put("/profiles/{profile_type}/{external_id}", response_model=ProfileOutput)
    @app.put("/records/{profile_type}/{external_id}", response_model=ProfileOutput)
    def save_profile(
        profile_type: str,
        external_id: str,
        payload: ProfileInput,
        user: Annotated[User, Depends(current_user)],
        db: Annotated[Session, Depends(get_db)],
    ) -> ProfileOutput:
        if profile_type not in PROFILE_TYPES or not external_id.strip() or len(external_id) > 160:
            raise HTTPException(status_code=422, detail="A supported profile type and external ID are required.")
        validate_record(profile_type, payload.profile_data)
        record = get_profile_record(db, user.company_id, profile_type, external_id)
        if record is None:
            record = ProfileRecord(
                company_id=user.company_id,
                profile_type=profile_type,
                external_id=external_id,
                profile_data=payload.profile_data,
            )
            db.add(record)
        else:
            record.profile_data = payload.profile_data
        try:
            db.commit()
        except IntegrityError as error:
            db.rollback()
            raise HTTPException(status_code=409, detail="The record conflicts with an existing company record.") from error
        db.refresh(record)
        return ProfileOutput(profile_type=record.profile_type, external_id=record.external_id, profile_data=record.profile_data)

    @app.delete("/profiles/{profile_type}/{external_id}", status_code=status.HTTP_204_NO_CONTENT)
    @app.delete("/records/{profile_type}/{external_id}", status_code=status.HTTP_204_NO_CONTENT)
    def delete_profile(
        profile_type: str,
        external_id: str,
        user: Annotated[User, Depends(require_roles("company_admin", "manager"))],
        db: Annotated[Session, Depends(get_db)],
        request: Request,
    ) -> Response:
        if profile_type not in PROFILE_TYPES:
            raise HTTPException(status_code=404, detail="Unsupported record type.")
        record = get_profile_record(db, user.company_id, profile_type, external_id)
        if record is None:
            raise HTTPException(status_code=404, detail="Record was not found.")
        assets = db.scalars(
            select(MediaAsset).where(
                MediaAsset.company_id == user.company_id,
                MediaAsset.profile_type == profile_type,
                MediaAsset.external_id == external_id,
            ),
        ).all()
        file_names = [asset.file_name for asset in assets]
        for asset in assets:
            db.delete(asset)
        db.delete(record)
        db.commit()
        for file_name in file_names:
            (request.app.state.media_directory / file_name).unlink(missing_ok=True)
        return Response(status_code=status.HTTP_204_NO_CONTENT)

    def build_analytics(records: list[ProfileRecord]) -> dict:
        counts: dict[str, int] = {}
        lead_stages: dict[str, int] = {}
        property_statuses: dict[str, int] = {}
        visit_statuses: dict[str, int] = {}
        activity_by_day: dict[str, int] = {}
        for record in records:
            counts[record.profile_type] = counts.get(record.profile_type, 0) + 1
            data = record.profile_data
            if record.profile_type == "lead":
                stage = str(data.get("pipeline_stage", "Unspecified"))
                lead_stages[stage] = lead_stages.get(stage, 0) + 1
            elif record.profile_type == "property":
                availability = str(data.get("availability_status", "Unspecified"))
                property_statuses[availability] = property_statuses.get(availability, 0) + 1
            elif record.profile_type == "site_visit":
                visit_status = str(data.get("status", "Unspecified"))
                visit_statuses[visit_status] = visit_statuses.get(visit_status, 0) + 1
            day = record.updated_at.date().isoformat()
            activity_by_day[day] = activity_by_day.get(day, 0) + 1
        return {
            "counts": counts,
            "lead_stages": lead_stages,
            "property_statuses": property_statuses,
            "site_visit_statuses": visit_statuses,
            "activity_by_day": activity_by_day,
            "total_records": len(records),
        }

    @app.get("/dashboard")
    def get_dashboard(
        user: Annotated[User, Depends(current_user)],
        db: Annotated[Session, Depends(get_db)],
    ) -> dict:
        records = db.scalars(
            select(ProfileRecord).where(ProfileRecord.company_id == user.company_id),
        ).all()
        return {"as_of": datetime.now(timezone.utc), **build_analytics(records)}

    @app.get("/analytics")
    def get_analytics(
        user: Annotated[User, Depends(current_user)],
        db: Annotated[Session, Depends(get_db)],
        since: Annotated[datetime | None, Query()] = None,
        until: Annotated[datetime | None, Query()] = None,
    ) -> dict:
        if since is not None and until is not None and since > until:
            raise HTTPException(status_code=422, detail="'since' must be earlier than or equal to 'until'.")
        query = select(ProfileRecord).where(ProfileRecord.company_id == user.company_id)
        if since is not None:
            query = query.where(ProfileRecord.updated_at >= since)
        if until is not None:
            query = query.where(ProfileRecord.updated_at <= until)
        records = db.scalars(query).all()
        return {
            "since": since,
            "until": until,
            "generated_at": datetime.now(timezone.utc),
            **build_analytics(records),
        }

    @app.post("/media", response_model=MediaOutput, status_code=status.HTTP_201_CREATED)
    async def upload_media(
        request: Request,
        file: Annotated[UploadFile, File()],
        kind: str,
        profile_type: str,
        external_id: str,
        user: Annotated[User, Depends(current_user)],
        db: Annotated[Session, Depends(get_db)],
    ) -> MediaOutput:
        if profile_type not in PROFILE_TYPES | {"company", "employee"}:
            raise HTTPException(status_code=422, detail="Unsupported image owner type.")
        if kind not in {"property_image", "company_logo", "profile_photo"}:
            raise HTTPException(status_code=422, detail="Unsupported image kind.")
        if kind == "company_logo" and profile_type != "company":
            raise HTTPException(status_code=422, detail="Company logos must belong to a company profile.")
        if kind == "property_image" and profile_type != "property":
            raise HTTPException(status_code=422, detail="Property images must belong to a property record.")
        if kind == "company_logo" and user.role != "company_admin":
            raise HTTPException(status_code=403, detail="Only company admins can change the company logo.")
        if not external_id.strip() or len(external_id) > 160:
            raise HTTPException(status_code=422, detail="A valid image owner ID is required.")
        extension = ALLOWED_IMAGE_TYPES.get(file.content_type or "")
        if extension is None:
            raise HTTPException(status_code=415, detail="Upload a JPEG, PNG, WebP, or GIF image.")
        content = await file.read(MAX_IMAGE_BYTES + 1)
        if not content:
            raise HTTPException(status_code=400, detail="The uploaded image is empty.")
        if len(content) > MAX_IMAGE_BYTES:
            raise HTTPException(status_code=413, detail="Image exceeds the 20 MiB upload limit.")
        detected_type = detect_image_type(content)
        if detected_type != file.content_type:
            raise HTTPException(status_code=415, detail="Image bytes do not match the declared image type.")
        extension = ALLOWED_IMAGE_TYPES[detected_type]
        asset_id = uuid.uuid4().hex
        file_name = f"{asset_id}{extension}"
        target_dir: Path = request.app.state.media_directory
        target_dir.mkdir(parents=True, exist_ok=True)
        destination = target_dir / file_name
        destination.write_bytes(content)
        asset = MediaAsset(
            id=asset_id,
            company_id=user.company_id,
            profile_type=profile_type,
            external_id=external_id,
            kind=kind,
            file_name=file_name,
            original_name=(file.filename or "image").replace("\\", "_").replace("/", "_")[:255],
            content_type=file.content_type or "application/octet-stream",
        )
        try:
            db.add(asset)
            db.commit()
        except Exception:
            db.rollback()
            destination.unlink(missing_ok=True)
            raise
        if kind == "company_logo":
            company = db.get(Company, user.company_id)
            if company is not None:
                old_assets = db.scalars(
                    select(MediaAsset).where(
                        MediaAsset.company_id == user.company_id,
                        MediaAsset.profile_type == "company",
                        MediaAsset.kind == "company_logo",
                    ),
                ).all()
                old_file_names = [old_asset.file_name for old_asset in old_assets if old_asset.id != asset_id]
                for old_asset in old_assets:
                    if old_asset.id != asset_id:
                        db.delete(old_asset)
                company.profile_data = {**company.profile_data, "logo_uri": media_url(request, asset)}
                db.commit()
                for old_file_name in old_file_names:
                    (target_dir / old_file_name).unlink(missing_ok=True)
        elif kind == "profile_photo" and profile_type == "employee":
            employee = db.scalar(
                select(Employee).where(
                    Employee.company_id == user.company_id,
                    (Employee.employee_code == external_id) | (Employee.email == external_id.lower()),
                ),
            )
            if employee is not None:
                employee.photo_uri = media_url(request, asset)
                db.commit()
        return MediaOutput(
            asset_id=asset_id,
            url=media_url(request, asset),
            content_type=asset.content_type,
            original_name=asset.original_name,
        )

    @app.get("/media/{media_id}", name="read_media")
    def read_media(
        media_id: str,
        request: Request,
        db: Annotated[Session, Depends(get_db)],
        access: Annotated[str | None, Query()] = None,
    ) -> FileResponse:
        asset = db.get(MediaAsset, media_id)
        if asset is None or access is None or not verify_media_access_signature(asset.id, asset.company_id, access):
            raise HTTPException(status_code=404, detail="Image was not found.")
        path = request.app.state.media_directory / asset.file_name
        if not path.is_file():
            raise HTTPException(status_code=404, detail="The stored image file is missing.")
        return FileResponse(path, media_type=asset.content_type, filename=asset.original_name)

    @app.delete("/company/logo", status_code=status.HTTP_204_NO_CONTENT)
    def delete_company_logo(
        user: Annotated[User, Depends(require_roles("company_admin"))],
        db: Annotated[Session, Depends(get_db)],
        request: Request,
    ) -> None:
        company = db.get(Company, user.company_id)
        if company is None:
            raise HTTPException(status_code=404, detail="Company profile was not found.")
        assets = db.scalars(
            select(MediaAsset).where(
                MediaAsset.company_id == user.company_id,
                MediaAsset.profile_type == "company",
                MediaAsset.kind == "company_logo",
            ),
        ).all()
        file_names = [asset.file_name for asset in assets]
        company.profile_data = {**company.profile_data, "logo_uri": ""}
        for asset in assets:
            db.delete(asset)
        db.commit()
        for file_name in file_names:
            (request.app.state.media_directory / file_name).unlink(missing_ok=True)

    @app.delete("/media/{media_id}", status_code=status.HTTP_204_NO_CONTENT)
    def delete_media(
        media_id: str,
        user: Annotated[User, Depends(require_roles("company_admin", "manager"))],
        db: Annotated[Session, Depends(get_db)],
        request: Request,
    ) -> None:
        asset = db.get(MediaAsset, media_id)
        if asset is None or asset.company_id != user.company_id:
            raise HTTPException(status_code=404, detail="Image was not found.")
        if asset.kind == "company_logo":
            raise HTTPException(status_code=409, detail="Use the company logo deletion endpoint.")
        if asset.profile_type == "employee":
            employee = db.scalar(
                select(Employee).where(
                    Employee.company_id == user.company_id,
                    (Employee.employee_code == asset.external_id) | (Employee.email == asset.external_id.lower()),
                ),
            )
            if employee is not None and asset.id in employee.photo_uri:
                employee.photo_uri = ""
        elif asset.profile_type in PROFILE_TYPES:
            record = get_profile_record(db, user.company_id, asset.profile_type, asset.external_id)
            if record is not None:
                data = dict(record.profile_data)
                data["photo_uris"] = [url for url in data.get("photo_uris", []) if asset.id not in str(url)]
                if asset.id in str(data.get("photo_uri", "")):
                    data["photo_uri"] = ""
                if asset.id in str(data.get("photo_url", "")):
                    data["photo_url"] = ""
                record.profile_data = data
        file_name = asset.file_name
        db.delete(asset)
        db.commit()
        (request.app.state.media_directory / file_name).unlink(missing_ok=True)

    return app


app = create_app()
