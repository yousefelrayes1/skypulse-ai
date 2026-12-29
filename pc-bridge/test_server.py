"""Automated tests for SkyPulse AI PC Bridge."""

import os
import sys
from pathlib import Path

os.environ["SKYPULSE_BRIDGE_TOKEN"] = "sp_test_token_only"

from fastapi.testclient import TestClient

sys.path.insert(0, str(Path(__file__).parent))
import server  # noqa: E402

client = TestClient(server.app)
AUTH = {"Authorization": "Bearer sp_test_token_only"}


def test_health_no_auth_required():
    r = client.get("/health")
    assert r.status_code == 200
    data = r.json()
    assert data["status"] == "ok"
    assert data["service"] == "skypulse-pc-bridge"


def test_auth_required_for_clipboard():
    assert client.get("/clipboard").status_code == 401
    assert client.get("/clipboard", headers={"Authorization": "Bearer wrong"}).status_code == 403


def test_clipboard_roundtrip():
    r = client.post("/clipboard", json={"text": "hello skypulse", "source": "android"}, headers=AUTH)
    assert r.status_code == 200
    assert r.json()["ok"] is True

    g = client.get("/clipboard", headers=AUTH)
    assert g.status_code == 200
    assert "text" in g.json()


def test_files_list_and_read_and_traversal_blocked():
    sample = server.BRIDGE_ROOT / "sample_note.txt"
    sample.write_text("Line 1\nLine 2\nLine 3\n", encoding="utf-8")
    try:
        listing = client.get("/files", headers=AUTH)
        assert listing.status_code == 200
        names = [x["name"] for x in listing.json()["items"]]
        assert "sample_note.txt" in names

        read = client.post("/files/read", json={"rel_path": "sample_note.txt", "max_lines": 2}, headers=AUTH)
        assert read.status_code == 200
        body = read.json()
        assert body["total_lines"] == 3
        assert body["truncated"] is True
        assert body["preview"] == "Line 1\nLine 2"

        bad = client.post("/files/read", json={"rel_path": "../../etc/passwd"}, headers=AUTH)
        assert bad.status_code == 400
    finally:
        sample.unlink(missing_ok=True)


def test_launch_requires_confirmation():
    r = client.post("/apps/launch", json={"app_id": "calculator", "confirmed": False}, headers=AUTH)
    assert r.status_code == 200
    assert r.json()["needs_confirmation"] is True
    bad = client.post("/apps/launch", json={"app_id": "not_allowed", "confirmed": True}, headers=AUTH)
    assert bad.status_code == 404
