# AirProp backend

## Setup and migrations

Install `requirements.txt`, configure `DATABASE_URL` and a random `JWT_SECRET_KEY` of at least 32 bytes, then run from the backend directory:

```powershell
Set-Location backend
python -m alembic upgrade head
uvicorn main:app
```

For an existing development database created by the earlier `Base.metadata.create_all` startup, inspect it first, then mark the original schema baseline and apply the team migration:

```powershell
Set-Location backend
python -m alembic stamp 0001_initial_schema
python -m alembic upgrade head
```

Do not stamp a database unless its tables match `0001_initial_schema`. The application no longer creates tables at startup; migrations are an explicit deployment step.

Run backend tests from the repository root:

```powershell
backend\venv\Scripts\python.exe -m pytest backend\tests
```

## API modules

All business data is scoped to the authenticated user's company.

| Module | Endpoints |
| --- | --- |
| Authentication | `POST /auth/register`, `POST /auth/login`, `GET /auth/me` |
| Company | `GET /company/profile`, `PUT /company/profile` |
| Team and employees | `POST /team/invitations`, `GET /team/invitations`, `POST /team/invitations/accept`, `POST /team/invitations/{id}/resend`, `DELETE /team/invitations/{id}`, `GET /team/employees`, `PUT /team/employees/{id}`, `DELETE /team/employees/{id}` |
| Business records | `GET /records/{type}`, `GET /records/{type}/{id}`, `PUT /records/{type}/{id}`, `DELETE /records/{type}/{id}` |
| Compatibility profiles | The same read/upsert operations are available under `/profiles/{type}` |
| Dashboard and analytics | `GET /dashboard`, `GET /analytics?since=...&until=...` |
| Media | `POST /media`, signed-capability `GET /media/{id}?access=...`, authenticated `DELETE /media/{id}`, admin-only `DELETE /company/logo` |

Business record types include agents, channel partners, buyers, sellers, properties, leads, site visits, transactions, follow-ups, branches, invitations, communications, and related activity records. These records use the company-scoped `profile_records` JSON table; employee login/profile data uses relational `users`, `employees`, and `team_invitations` tables.

## Media access

Uploads are limited to 20 MiB and JPEG, PNG, GIF, or WebP. The server verifies both the declared MIME type and the file signature, stores original bytes, and returns a URL signed with `JWT_SECRET_KEY`. The signed URL is a bearer capability and does not expire; deleting the image or rotating the signing secret invalidates it. The API does not send invitation emails; an authorized caller receives the invitation token and must deliver it through an approved channel.

## Completion limitations

- Most CRM modules are stored as validated company-scoped JSON in `profile_records`; they are not yet normalized into relational lead, property, site-visit, and transaction tables with database-enforced relationships.
- Invitation tokens are returned to authorized callers, but there is no email delivery integration. Account password recovery is also not implemented; the Android app reports this limitation rather than pretending a remote reset succeeded.
- The Android app synchronizes business records into Room and currently derives dashboard and analytics screens from those synced records. The API aggregate endpoints exist, but those screens do not yet render the aggregate endpoint responses directly.
- Media capability URLs do not expire. Production deployments should use expiring URLs or authenticated media reads, and configure storage, request-size, and rate limits at the deployment boundary.
- Android runtime/device verification and end-to-end testing against a deployed PostgreSQL-backed API remain required. Backend tests use isolated databases; they do not migrate or modify the configured PostgreSQL database.
