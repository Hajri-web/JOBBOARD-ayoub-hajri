@echo off
title GATEWAY 8080
cd /d "%~dp0..\apigateway"
call mvnw.cmd spring-boot:run
pause
