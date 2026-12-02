@echo off
title MEETING 8083
cd /d "%~dp0..\microservices\meeting"
if not exist node_modules call npm install
call npm start
pause
