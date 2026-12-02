@echo off
title CANDITATURE 8085
cd /d "%~dp0..\microservices\canditature"
call mvnw.cmd spring-boot:run
pause
