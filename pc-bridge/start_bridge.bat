@echo off
echo Starting SkyPulse AI PC Bridge on Windows...
if not exist .venv (
    python -m venv .venv
)
call .venv\Scripts\activate.bat
pip install -q -r requirements.txt
set SKYPULSE_HOST=0.0.0.0
set SKYPULSE_PORT=8765
python server.py
pause
