@echo off
title NOTIFICATION 8084
cd /d "%~dp0..\microservices\notification"
if not exist .venv python -m venv .venv
call .venv\Scripts\activate.bat
pip install -r requirements.txt
uvicorn app.main:app --port 8084
pause
