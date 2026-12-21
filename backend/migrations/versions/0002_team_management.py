"""Add team invitations, employee profiles, and active account status.

Revision ID: 0002_team_management
Revises: 0001_initial_schema
"""

from alembic import op
import sqlalchemy as sa


revision = "0002_team_management"
down_revision = "0001_initial_schema"
branch_labels = None
depends_on = None


def upgrade() -> None:
    op.add_column("users", sa.Column("is_active", sa.Boolean(), nullable=False, server_default=sa.true()))
    op.create_table(
        "employees",
        sa.Column("id", sa.Integer(), primary_key=True),
        sa.Column("company_id", sa.Integer(), sa.ForeignKey("companies.id", ondelete="CASCADE"), nullable=False),
        sa.Column("user_id", sa.Integer(), sa.ForeignKey("users.id", ondelete="SET NULL"), nullable=True, unique=True),
        sa.Column("employee_code", sa.String(length=80), nullable=False),
        sa.Column("full_name", sa.String(length=200), nullable=False),
        sa.Column("email", sa.String(length=320), nullable=False),
        sa.Column("phone", sa.String(length=40), nullable=False, server_default=""),
        sa.Column("department", sa.String(length=100), nullable=False),
        sa.Column("role", sa.String(length=40), nullable=False, server_default="employee"),
        sa.Column("manager_id", sa.Integer(), sa.ForeignKey("employees.id", ondelete="SET NULL"), nullable=True),
        sa.Column("photo_uri", sa.String(length=2048), nullable=False, server_default=""),
        sa.Column("status", sa.String(length=30), nullable=False, server_default="Invited"),
        sa.Column("created_at", sa.DateTime(timezone=True), nullable=False),
        sa.Column("updated_at", sa.DateTime(timezone=True), nullable=False),
        sa.UniqueConstraint("company_id", "email", name="uq_employee_company_email"),
        sa.UniqueConstraint("company_id", "employee_code", name="uq_employee_company_code"),
    )
    op.create_index("ix_employees_id", "employees", ["id"], unique=False)
    op.create_index("ix_employees_company_id", "employees", ["company_id"], unique=False)

    op.create_table(
        "team_invitations",
        sa.Column("id", sa.String(length=32), primary_key=True),
        sa.Column("company_id", sa.Integer(), sa.ForeignKey("companies.id", ondelete="CASCADE"), nullable=False),
        sa.Column("invited_by_id", sa.Integer(), sa.ForeignKey("users.id", ondelete="CASCADE"), nullable=False),
        sa.Column("email", sa.String(length=320), nullable=False),
        sa.Column("full_name", sa.String(length=200), nullable=False),
        sa.Column("department", sa.String(length=100), nullable=False),
        sa.Column("role", sa.String(length=40), nullable=False, server_default="employee"),
        sa.Column("manager_name", sa.String(length=200), nullable=False, server_default=""),
        sa.Column("token_digest", sa.String(length=64), nullable=False, unique=True),
        sa.Column("status", sa.String(length=30), nullable=False, server_default="Pending"),
        sa.Column("expires_at", sa.DateTime(timezone=True), nullable=False),
        sa.Column("accepted_at", sa.DateTime(timezone=True), nullable=True),
        sa.Column("created_at", sa.DateTime(timezone=True), nullable=False),
    )
    op.create_index("ix_team_invitations_company_id", "team_invitations", ["company_id"], unique=False)
    op.create_index("ix_team_invitations_invited_by_id", "team_invitations", ["invited_by_id"], unique=False)
    op.create_index("ix_team_invitations_email", "team_invitations", ["email"], unique=False)


def downgrade() -> None:
    op.drop_index("ix_team_invitations_email", table_name="team_invitations")
    op.drop_index("ix_team_invitations_invited_by_id", table_name="team_invitations")
    op.drop_index("ix_team_invitations_company_id", table_name="team_invitations")
    op.drop_table("team_invitations")
    op.drop_index("ix_employees_company_id", table_name="employees")
    op.drop_index("ix_employees_id", table_name="employees")
    op.drop_table("employees")
    op.drop_column("users", "is_active")
