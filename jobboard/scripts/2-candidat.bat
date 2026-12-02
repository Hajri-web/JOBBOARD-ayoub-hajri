@echo off
title CANDIDAT 8081
cd /d "%~dp0..\microservices\candidat"
call mvnw.cmd spring-boot:run
pause
