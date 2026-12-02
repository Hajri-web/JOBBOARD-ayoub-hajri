@echo off
title EUREKA 8761
cd /d "%~dp0..\eureka"
call mvnw.cmd spring-boot:run
pause
