"""
SkyPulse AI • PC Bridge Server (Windows / Linux / macOS)
-------------------------------------------------------
A lightweight, privacy-first LAN / Tailscale bridge connecting the
SkyPulse Android app (and Web Studio) to a user's computer.

Features:
- Bearer token authentication (auto-generated on first run if not set)
- Shared clipboard sync (GET /clipboard, POST /clipboard)
- Sandboxed file listing & safe text summary reader (/files, /files/read)
- Allowlisted app launcher with Safety Gate flag (/apps/launch)
- Ollama local LLM status & proxy check (/ollama/status)
- Health & capabilities discovery (/health)

No personal data or hardcoded paths are included.
"""

from __future__ import annotations

import os
import platform
import secrets
import shutil
import subprocess
import time
from pathlib import Path
from typing import Any, Optional

from fastapi import Depends, FastAPI, Header, HTTPException, Query
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel, Field

START_TIME = time.time()

# Configuration via environment variables (no hardcoded personal paths)
BRIDGE_ROOT = Path(os.environ.get("SKYPULSE_SHARED_DIR", str(Path.cwd() / "shared_files"))).resolve()
BRIDGE_ROOT.mkdir(parents=True, exist_ok=True)

DEFAULT_TOKEN = os.environ.get("SKYPULSE_BRIDGE_TOKEN", "")
if not DEFAULT_TOKEN:
    token_file = Path.cwd() / ".bridge_token"
    if token_file.exists():
        DEFAULT_TOKEN = token_file.read_text(encoding="utf-8").strip()
    else:
        DEFAULT_TOKEN = f"sp_{secrets.token_urlsafe(24)}"
        token_file.write_text(DEFAULT_TOKEN, encoding="utf-8")

MAX_READ_BYTES = int(os.environ.get("SKYPULSE_MAX_READ_BYTES", str(256 * 1024)))
OLLAMA_URL = os.environ.get("SKYPULSE_OLLAMA_URL", "http://127.0.0.1:11434")

# Safe allowlist of launchable apps (generic names mapped per OS)
ALLOWED_APPS: dict[str, dict[str, list[str]]] = {
    "notepad": {"Windows": ["notepad.exe"], "Linux": ["xdg-open"], "Darwin": ["open", "-a", "TextEdit"]},
    "calculator": {"Windows": ["calc.exe"], "Linux": ["gnome-calculator"], "Darwin": ["open", "-a", "Calculator"]},
    "browser": {"Windows": ["cmd", "/c", "start", "https://example.com"], "Linux": ["xdg-open", "https://example.com"], "Darwin": ["open", "https://example.com"]},
    "explorer": {"Windows": ["explorer.exe", str(BRIDGE_ROOT)], "Linux": ["xdg-open", str(BRIDGE_ROOT)], "Darwin": ["open", str(BRIDGE_ROOT)]},
}

# Sensitive actions that always require explicit user confirmation on the client
SAFETY_GATE_ACTIONS = {"delete", "transfer", "payment", "send_message", "shell"}

app = FastAPI(
    title="SkyPulse AI • PC Bridge",
    version="1.0.0",
    description="Local LAN / Tailscale bridge for SkyPulse AI Android app and Web Studio.",
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=False,
    allow_methods=["GET", "POST", "OPTIONS"],
    allow_headers=["Authorization", "Content-Type"],
)

# In-memory clipboard fallback (synced with OS clipboard when available)
_clipboard_state: dict[str, Any] = {
    "text": "",
    "updated_at": time.time(),
    "source": "bridge",
}


def verify_token(authorization: Optional[str] = Header(default=None)) -> None:
    if not authorization or not authorization.startswith("Bearer "):
        raise HTTPException(status_code=401, detail="Missing Bearer token")
    provided = authorization.removeprefix("Bearer ").strip()
    if not secrets.compare_digest(provided, DEFAULT_TOKEN):
        raise HTTPException(status_code=403, detail="Invalid bridge token")


def _safe_resolve(rel_path: str) -> Path:
    candidate = (BRIDGE_ROOT / rel_path).resolve()
    try:
        candidate.relative_to(BRIDGE_ROOT)
    except ValueError:
        raise HTTPException(status_code=400, detail="Path escapes shared root directory")
    return candidate


def _read_os_clipboard() -> Optional[str]:
    system = platform.system()
    try:
        if system == "Windows":
            res = subprocess.run(
                ["powershell", "-NoProfile", "-Command", "Get-Clipboard"],
                capture_output=True, text=True, timeout=3, check=False,
            )
            if res.returncode == 0:
                return res.stdout.rstrip("\r\n")
        elif system == "Darwin" and shutil.which("pbpaste"):
            res = subprocess.run(["pbpaste"], capture_output=True, text=True, timeout=3, check=False)
            if res.returncode == 0:
                return res.stdout
        elif system == "Linux" and shutil.which("xclip"):
            res = subprocess.run(["xclip", "-o", "-selection", "clipboard"], capture_output=True, text=True, timeout=3, check=False)
            if res.returncode == 0:
                return res.stdout
    except Exception:
        pass
    return None


def _write_os_clipboard(text: str) -> bool:
    system = platform.system()
    try:
        if system == "Windows":
            res = subprocess.run(
                ["powershell", "-NoProfile", "-Command", "$input | Set-Clipboard"],
                input=text, text=True, timeout=3, check=False,
            )
            return res.returncode == 0
        elif system == "Darwin" and shutil.which("pbcopy"):
            res = subprocess.run(["pbcopy"], input=text, text=True, timeout=3, check=False)
            return res.returncode == 0
        elif system == "Linux" and shutil.which("xclip"):
            res = subprocess.run(["xclip", "-i", "-selection", "clipboard"], input=text, text=True, timeout=3, check=False)
            return res.returncode == 0
    except Exception:
        pass
    return False


class ClipboardPayload(BaseModel):
    text: str = Field(..., max_length=65536)
    source: str = Field(default="android", max_length=64)


class LaunchPayload(BaseModel):
    app_id: str = Field(..., max_length=64)
    confirmed: bool = Field(default=False)


class SummaryRequest(BaseModel):
    rel_path: str = Field(..., max_length=512)
    max_lines: int = Field(default=12, ge=1, le=200)


@app.get("/health")
def health() -> dict[str, Any]:
    return {
        "status": "ok",
        "service": "skypulse-pc-bridge",
        "version": "1.0.0",
        "os": platform.system(),
        "uptime_sec": round(time.time() - START_TIME, 1),
        "shared_dir_name": BRIDGE_ROOT.name,
        "capabilities": ["clipboard", "files", "apps", "ollama_status"],
        "auth_required": True,
    }


@app.get("/clipboard", dependencies=[Depends(verify_token)])
def get_clipboard() -> dict[str, Any]:
    os_text = _read_os_clipboard()
    if os_text is not None:
        return {"text": os_text, "source": "os", "updated_at": time.time()}
    return _clipboard_state


@app.post("/clipboard", dependencies=[Depends(verify_token)])
def set_clipboard(payload: ClipboardPayload) -> dict[str, Any]:
    synced_os = _write_os_clipboard(payload.text)
    _clipboard_state["text"] = payload.text
    _clipboard_state["source"] = payload.source
    _clipboard_state["updated_at"] = time.time()
    return {
        "ok": True,
        "synced_os": synced_os,
        "length": len(payload.text),
        "updated_at": _clipboard_state["updated_at"],
    }


@app.get("/files", dependencies=[Depends(verify_token)])
def list_files(subpath: str = Query(default="", max_length=512)) -> dict[str, Any]:
    target = _safe_resolve(subpath)
    if not target.exists():
        raise HTTPException(status_code=404, detail="Directory not found")
    if not target.is_dir():
        raise HTTPException(status_code=400, detail="Target is not a directory")

    items = []
    for entry in sorted(target.iterdir(), key=lambda p: (not p.is_dir(), p.name.lower())):
        if entry.name.startswith("."):
            continue
        stat = entry.stat()
        items.append({
            "name": entry.name,
            "rel_path": str(entry.relative_to(BRIDGE_ROOT)).replace("\\", "/"),
            "is_dir": entry.is_dir(),
            "size_bytes": 0 if entry.is_dir() else stat.st_size,
            "modified_at": stat.st_mtime,
        })
    return {"subpath": subpath, "count": len(items), "items": items}


@app.post("/files/read", dependencies=[Depends(verify_token)])
def read_file_summary(req: SummaryRequest) -> dict[str, Any]:
    target = _safe_resolve(req.rel_path)
    if not target.exists() or not target.is_file():
        raise HTTPException(status_code=404, detail="File not found")

    size = target.stat().st_size
    if size > MAX_READ_BYTES * 8:
        raise HTTPException(status_code=413, detail="File too large for direct summary")

    raw = target.read_bytes()[:MAX_READ_BYTES]
    try:
        text = raw.decode("utf-8")
    except UnicodeDecodeError:
        return {
            "rel_path": req.rel_path,
            "is_binary": True,
            "size_bytes": size,
            "preview": f"Binary file ({size} bytes) — cannot preview as text.",
        }

    lines = text.splitlines()
    preview = "\n".join(lines[: req.max_lines])
    return {
        "rel_path": req.rel_path,
        "is_binary": False,
        "size_bytes": size,
        "total_lines": len(lines),
        "truncated": len(lines) > req.max_lines or size > MAX_READ_BYTES,
        "preview": preview,
    }


@app.get("/apps", dependencies=[Depends(verify_token)])
def list_apps() -> dict[str, Any]:
    return {"allowed_apps": sorted(ALLOWED_APPS.keys()), "safety_gate_actions": sorted(SAFETY_GATE_ACTIONS)}


@app.post("/apps/launch", dependencies=[Depends(verify_token)])
def launch_app(payload: LaunchPayload) -> dict[str, Any]:
    app_id = payload.app_id.strip().lower()
    if app_id not in ALLOWED_APPS:
        raise HTTPException(status_code=404, detail=f"App '{app_id}' is not in the allowlist")
    if not payload.confirmed:
        return {
            "ok": False,
            "needs_confirmation": True,
            "message": f"Safety Gate: confirm launching '{app_id}' on the PC.",
        }

    system = platform.system()
    cmd = ALLOWED_APPS[app_id].get(system)
    if not cmd:
        raise HTTPException(status_code=400, detail=f"No launcher configured for OS: {system}")

    try:
        subprocess.Popen(cmd, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL)
        return {"ok": True, "launched": app_id, "os": system}
    except Exception as exc:
        raise HTTPException(status_code=500, detail=f"Launch failed: {exc}")


@app.get("/ollama/status", dependencies=[Depends(verify_token)])
def ollama_status() -> dict[str, Any]:
    try:
        import urllib.request
        import json

        req = urllib.request.Request(f"{OLLAMA_URL.rstrip('/')}/api/tags", method="GET")
        with urllib.request.urlopen(req, timeout=2.5) as resp:
            data = json.loads(resp.read().decode("utf-8"))
            models = [m.get("name", "") for m in data.get("models", [])]
            return {"online": True, "url": OLLAMA_URL, "models": models}
    except Exception:
        return {"online": False, "url": OLLAMA_URL, "models": []}


if __name__ == "__main__":
    import uvicorn

    host = os.environ.get("SKYPULSE_HOST", "127.0.0.1")
    port = int(os.environ.get("SKYPULSE_PORT", "8765"))
    print("=" * 56)
    print("  SkyPulse AI • PC Bridge")
    print(f"  Listening : http://{host}:{port}")
    print(f"  Shared Dir: {BRIDGE_ROOT}")
    print(f"  Auth Token: {DEFAULT_TOKEN}")
    print("=" * 56)
    uvicorn.run(app, host=host, port=port)
