from collections.abc import Iterator

import pytest
from fastapi.testclient import TestClient
from sqlalchemy import create_engine
from sqlalchemy.pool import StaticPool

from database import Base
from main import create_app


@pytest.fixture
def client(tmp_path, monkeypatch) -> Iterator[TestClient]:
    monkeypatch.setenv("JWT_SECRET_KEY", "local-test-secret-that-is-long-enough-32")
    engine = create_engine(
        "sqlite://",
        connect_args={"check_same_thread": False},
        poolclass=StaticPool,
    )
    Base.metadata.create_all(bind=engine)
    app = create_app(database_engine=engine, media_directory=tmp_path, initialize_database=False)
    with TestClient(app) as test_client:
        yield test_client
    engine.dispose()


def register(client: TestClient, email: str, company_name: str) -> dict:
    response = client.post(
        "/auth/register",
        json={
            "email": email,
            "password": "StrongPassword#21",
            "full_name": "AirProp Admin",
            "company_profile": {"company_name": company_name, "company_email": email},
        },
    )
    assert response.status_code == 201
    return response.json()


def auth_header(token: str) -> dict[str, str]:
    return {"Authorization": f"Bearer {token}"}


def test_profile_updates_are_authenticated_and_isolated_by_company(client: TestClient) -> None:
    first = register(client, "first@example.com", "First Realty")
    second = register(client, "second@example.com", "Second Realty")

    unauthenticated = client.get("/company/profile")
    assert unauthenticated.status_code == 401

    saved = client.put(
        "/profiles/buyer/BUY-42",
        headers=auth_header(first["access_token"]),
        json={"profile_data": {"full_name": "Updated Buyer", "email": "buyer@example.com"}},
    )
    assert saved.status_code == 200
    assert saved.json()["profile_data"]["full_name"] == "Updated Buyer"

    hidden_from_other_company = client.get(
        "/profiles/buyer/BUY-42",
        headers=auth_header(second["access_token"]),
    )
    assert hidden_from_other_company.status_code == 404

    login_response = client.post(
        "/auth/login",
        json={"email": "first@example.com", "password": "StrongPassword#21"},
    )
    assert login_response.status_code == 200
    assert login_response.json()["user"]["email"] == "first@example.com"


def test_logo_upload_preserves_bytes_and_delete_clears_db_and_file(client: TestClient, tmp_path) -> None:
    account = register(client, "logo@example.com", "Logo Realty")
    headers = auth_header(account["access_token"])
    original_bytes = b"\x89PNG\r\n\x1a\noriginal-image-bytes"

    uploaded = client.post(
        "/media?kind=company_logo&profile_type=company&external_id=me",
        headers=headers,
        files={"file": ("company.png", original_bytes, "image/png")},
    )
    assert uploaded.status_code == 201
    result = uploaded.json()
    assert client.get(result["url"]).content == original_bytes
    raw_url = result["url"].split("?", maxsplit=1)[0]
    assert client.get(raw_url).status_code == 404
    tampered_url = result["url"][:-1] + ("0" if result["url"][-1] != "0" else "1")
    assert client.get(tampered_url).status_code == 404
    assert client.get("/company/profile", headers=headers).json()["logo_uri"] == result["url"]

    deleted = client.delete("/company/logo", headers=headers)
    assert deleted.status_code == 204
    assert client.get("/company/profile", headers=headers).json()["logo_uri"] == ""
    assert client.get(result["url"]).status_code == 404
    assert list(tmp_path.iterdir()) == []


def test_employee_invitation_creates_role_scoped_account_and_can_be_deactivated(client: TestClient) -> None:
    admin = register(client, "admin@example.com", "Admin Realty")
    headers = auth_header(admin["access_token"])
    invitation_response = client.post(
        "/team/invitations",
        headers=headers,
        json={
            "email": "employee@example.com",
            "full_name": "Ari Employee",
            "department": "Sales",
            "role": "employee",
        },
    )
    assert invitation_response.status_code == 201
    invitation = invitation_response.json()
    assert invitation["invite_token"]

    accepted = client.post(
        "/team/invitations/accept",
        json={
            "invitation_id": invitation["id"],
            "invite_token": invitation["invite_token"],
            "password": "EmployeePassword#2",
        },
    )
    assert accepted.status_code == 200
    employee_token = accepted.json()["access_token"]
    assert accepted.json()["user"]["role"] == "employee"
    assert client.put("/company/profile", headers=auth_header(employee_token), json={"company_name": "Changed"}).status_code == 403

    employees = client.get("/team/employees", headers=headers)
    assert employees.status_code == 200
    assert employees.json()[0]["email"] == "employee@example.com"
    employee_id = employees.json()[0]["id"]
    update = client.put(
        f"/team/employees/{employee_id}",
        headers=headers,
        json={
            "full_name": "Ari Updated",
            "phone": "+1 555 0100",
            "department": "Operations",
            "role": "employee",
            "photo_uri": "",
            "status": "Active",
        },
    )
    assert update.status_code == 200
    assert update.json()["full_name"] == "Ari Updated"

    assert client.delete(
        f"/team/employees/{employee_id}",
        headers=auth_header(employee_token),
    ).status_code == 403
    assert client.delete(f"/team/employees/{employee_id}", headers=headers).status_code == 204
    assert client.post(
        "/auth/login",
        json={"email": "employee@example.com", "password": "EmployeePassword#2"},
    ).status_code == 401


def test_module_records_and_analytics_are_company_scoped_and_validated(client: TestClient) -> None:
    first = register(client, "records@example.com", "Records Realty")
    second = register(client, "other@example.com", "Other Realty")
    headers = auth_header(first["access_token"])

    lead = client.put(
        "/records/lead/LEAD-1",
        headers=headers,
        json={"profile_data": {"full_name": "Buyer One", "pipeline_stage": "Qualified"}},
    )
    property_record = client.put(
        "/records/property/PROP-1",
        headers=headers,
        json={"profile_data": {"title": "Original Listing", "availability_status": "Available"}},
    )
    visit = client.put(
        "/records/site_visit/VISIT-1",
        headers=headers,
        json={"profile_data": {"visit_code": "VISIT-1", "status": "Scheduled"}},
    )
    assert [lead.status_code, property_record.status_code, visit.status_code] == [200, 200, 200]
    assert client.put(
        "/records/lead/INVALID",
        headers=headers,
        json={"profile_data": {"pipeline_stage": "New"}},
    ).status_code == 422

    dashboard = client.get("/dashboard", headers=headers)
    assert dashboard.status_code == 200
    assert dashboard.json()["counts"]["lead"] == 1
    assert dashboard.json()["lead_stages"]["Qualified"] == 1
    assert dashboard.json()["counts"]["property"] == 1
    assert dashboard.json()["site_visit_statuses"]["Scheduled"] == 1

    other_dashboard = client.get("/dashboard", headers=auth_header(second["access_token"]))
    assert other_dashboard.status_code == 200
    assert other_dashboard.json()["total_records"] == 0
    assert client.delete("/records/lead/LEAD-1", headers=headers).status_code == 204
    assert client.get("/records/lead/LEAD-1", headers=headers).status_code == 404


def test_image_upload_rejects_mismatched_mime_and_scoped_delete(client: TestClient) -> None:
    first = register(client, "image-owner@example.com", "Image Owner")
    second = register(client, "image-other@example.com", "Image Other")
    headers = auth_header(first["access_token"])
    invalid = client.post(
        "/media?kind=profile_photo&profile_type=buyer&external_id=BUY-1",
        headers=headers,
        files={"file": ("wrong.png", b"\x89PNG\r\n\x1a\nbytes", "image/jpeg")},
    )
    assert invalid.status_code == 415

    uploaded = client.post(
        "/media?kind=profile_photo&profile_type=buyer&external_id=BUY-1",
        headers=headers,
        files={"file": ("buyer.png", b"\x89PNG\r\n\x1a\nvalid-bytes", "image/png")},
    )
    assert uploaded.status_code == 201
    media_id = uploaded.json()["asset_id"]
    url = uploaded.json()["url"]
    assert client.delete(f"/media/{media_id}", headers=auth_header(second["access_token"])).status_code == 404
    assert client.get(url).status_code == 200
    assert client.delete(f"/media/{media_id}", headers=headers).status_code == 204
    assert client.get(url).status_code == 404

