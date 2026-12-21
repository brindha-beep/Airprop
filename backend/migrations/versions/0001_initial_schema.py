"""Create the original AirProp backend tables.

Revision ID: 0001_initial_schema
Revises:
"""

from alembic import op
import sqlalchemy as sa


revision = "0001_initial_schema"
down_revision = None
branch_labels = None
depends_on = None


def upgrade() -> None:
    op.create_table(
        "companies",
        sa.Column("id", sa.Integer(), primary_key=True),
        sa.Column("company_name", sa.String(length=200), nullable=False),
        sa.Column("profile_data", sa.JSON(), nullable=False),
        sa.Column("created_at", sa.DateTime(timezone=True), nullable=False),
        sa.Column("updated_at", sa.DateTime(timezone=True), nullable=False),
    )
    op.create_index("ix_companies_id", "companies", ["id"], unique=False)

    op.create_table(
        "users",
        sa.Column("id", sa.Integer(), primary_key=True),
        sa.Column("company_id", sa.Integer(), sa.ForeignKey("companies.id", ondelete="CASCADE"), nullable=False),
        sa.Column("email", sa.String(length=320), nullable=False),
        sa.Column("password_hash", sa.String(length=256), nullable=False),
        sa.Column("full_name", sa.String(length=200), nullable=False),
        sa.Column("role", sa.String(length=40), nullable=False),
        sa.Column("created_at", sa.DateTime(timezone=True), nullable=False),
    )
    op.create_index("ix_users_id", "users", ["id"], unique=False)
    op.create_index("ix_users_company_id", "users", ["company_id"], unique=False)
    op.create_index("ix_users_email", "users", ["email"], unique=True)

    op.create_table(
        "profile_records",
        sa.Column("id", sa.Integer(), primary_key=True),
        sa.Column("company_id", sa.Integer(), sa.ForeignKey("companies.id", ondelete="CASCADE"), nullable=False),
        sa.Column("profile_type", sa.String(length=40), nullable=False),
        sa.Column("external_id", sa.String(length=160), nullable=False),
        sa.Column("profile_data", sa.JSON(), nullable=False),
        sa.Column("updated_at", sa.DateTime(timezone=True), nullable=False),
        sa.UniqueConstraint("company_id", "profile_type", "external_id", name="uq_profile_external_id"),
    )
    op.create_index("ix_profile_records_id", "profile_records", ["id"], unique=False)
    op.create_index("ix_profile_records_company_id", "profile_records", ["company_id"], unique=False)
    op.create_index("ix_profile_records_profile_type", "profile_records", ["profile_type"], unique=False)

    op.create_table(
        "media_assets",
        sa.Column("id", sa.String(length=32), primary_key=True),
        sa.Column("company_id", sa.Integer(), sa.ForeignKey("companies.id", ondelete="CASCADE"), nullable=False),
        sa.Column("profile_type", sa.String(length=40), nullable=False),
        sa.Column("external_id", sa.String(length=160), nullable=False),
        sa.Column("kind", sa.String(length=40), nullable=False),
        sa.Column("file_name", sa.String(length=100), nullable=False),
        sa.Column("original_name", sa.String(length=255), nullable=False),
        sa.Column("content_type", sa.String(length=80), nullable=False),
        sa.Column("created_at", sa.DateTime(timezone=True), nullable=False),
        sa.UniqueConstraint("file_name", name="uq_media_assets_file_name"),
    )
    op.create_index("ix_media_assets_company_id", "media_assets", ["company_id"], unique=False)
    op.create_index("ix_media_assets_profile_type", "media_assets", ["profile_type"], unique=False)
    op.create_index("ix_media_assets_external_id", "media_assets", ["external_id"], unique=False)


def downgrade() -> None:
    op.drop_index("ix_media_assets_external_id", table_name="media_assets")
    op.drop_index("ix_media_assets_profile_type", table_name="media_assets")
    op.drop_index("ix_media_assets_company_id", table_name="media_assets")
    op.drop_table("media_assets")
    op.drop_index("ix_profile_records_profile_type", table_name="profile_records")
    op.drop_index("ix_profile_records_company_id", table_name="profile_records")
    op.drop_index("ix_profile_records_id", table_name="profile_records")
    op.drop_table("profile_records")
    op.drop_index("ix_users_email", table_name="users")
    op.drop_index("ix_users_company_id", table_name="users")
    op.drop_index("ix_users_id", table_name="users")
    op.drop_table("users")
    op.drop_index("ix_companies_id", table_name="companies")
    op.drop_table("companies")
