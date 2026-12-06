import json
from datetime import datetime, timezone
from uuid import UUID
import psycopg
from psycopg.rows import dict_row
from .config import DATABASE_URL

def connect():
    return psycopg.connect(DATABASE_URL, row_factory=dict_row)

def init_db():
    with connect() as conn:
        conn.execute("""
        CREATE TABLE IF NOT EXISTS workflow_runs (
            workflow_id UUID PRIMARY KEY,
            project_id UUID NULL REFERENCES projects(id) ON DELETE SET NULL,
            request_text TEXT NOT NULL,
            provider VARCHAR(32) NOT NULL,
            model VARCHAR(120) NOT NULL,
            requires_approval BOOLEAN NOT NULL DEFAULT FALSE,
            status VARCHAR(32) NOT NULL,
            title VARCHAR(200),
            plan_json JSONB,
            outputs_json JSONB NOT NULL DEFAULT '{}'::jsonb,
            error_message TEXT,
            metadata_json JSONB NOT NULL DEFAULT '{}'::jsonb,
            created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
            updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
        )
        """)
        conn.execute("CREATE INDEX IF NOT EXISTS idx_workflow_runs_status_created ON workflow_runs(status, created_at DESC)")
        conn.commit()

def create_run(workflow_id: UUID, payload: dict, provider: str, model: str):
    with connect() as conn:
        conn.execute("""
          INSERT INTO workflow_runs(workflow_id,project_id,request_text,provider,model,requires_approval,status,metadata_json)
          VALUES (%s,%s,%s,%s,%s,%s,'CREATED',%s::jsonb)
        """, (workflow_id, payload.get("project_id"), payload["request"], provider, model,
              payload.get("requires_approval", False), json.dumps(payload.get("metadata", {}))))
        conn.commit()

def update_run(workflow_id: UUID, **fields):
    allowed = {"status", "title", "plan_json", "outputs_json", "error_message"}
    assignments, values = [], []
    for key, value in fields.items():
        if key not in allowed:
            raise ValueError(f"Unsupported workflow field: {key}")
        if key.endswith("_json"):
            value = json.dumps(value)
            assignments.append(f"{key}=%s::jsonb")
        else:
            assignments.append(f"{key}=%s")
        values.append(value)
    if not assignments:
        return
    assignments.append("updated_at=CURRENT_TIMESTAMP")
    values.append(workflow_id)
    with connect() as conn:
        conn.execute(f"UPDATE workflow_runs SET {', '.join(assignments)} WHERE workflow_id=%s", values)
        conn.commit()

def get_run(workflow_id: UUID):
    with connect() as conn:
        return conn.execute("SELECT * FROM workflow_runs WHERE workflow_id=%s", (workflow_id,)).fetchone()

def list_runs(limit: int = 50):
    with connect() as conn:
        return conn.execute("SELECT * FROM workflow_runs ORDER BY created_at DESC LIMIT %s", (limit,)).fetchall()

def to_dict(row):
    if not row:
        return None
    return {
        "workflow_id": row["workflow_id"], "status": row["status"], "title": row["title"],
        "plan": row["plan_json"], "outputs": row["outputs_json"] or {},
        "error": row["error_message"],
        "created_at": row["created_at"].isoformat() if row["created_at"] else None,
        "updated_at": row["updated_at"].isoformat() if row["updated_at"] else None,
    }
