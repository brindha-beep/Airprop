from pathlib import Path

from alembic import command
from alembic.config import Config
from sqlalchemy import create_engine, inspect


BACKEND_DIR = Path(__file__).resolve().parents[1]


def test_fresh_database_migrates_to_head(tmp_path, monkeypatch) -> None:
    database_path = tmp_path / "airprop_migration_test.db"
    database_url = f"sqlite:///{database_path.as_posix()}"
    monkeypatch.setenv("DATABASE_URL", database_url)

    config = Config(str(BACKEND_DIR / "alembic.ini"))
    command.upgrade(config, "head")
    command.check(config)

    migrated_engine = create_engine(database_url)
    try:
        inspector = inspect(migrated_engine)
        assert {
            "companies",
            "users",
            "profile_records",
            "media_assets",
            "employees",
            "team_invitations",
            "alembic_version",
        }.issubset(set(inspector.get_table_names()))
        assert "is_active" in {column["name"] for column in inspector.get_columns("users")}
    finally:
        migrated_engine.dispose()
