@echo off
title JOB 8082 (H2)
cd /d "%~dp0..\microservices\job"
call mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=h2
pause
