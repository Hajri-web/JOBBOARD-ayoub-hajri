@echo off
echo Demarrage de Eureka...
start "" "%~dp01-eureka.bat"
timeout /t 25 /nobreak >nul
start "" "%~dp02-candidat.bat"
start "" "%~dp03-job.bat"
timeout /t 20 /nobreak >nul
start "" "%~dp04-canditature.bat"
start "" "%~dp05-meeting.bat"
start "" "%~dp06-notification.bat"
timeout /t 20 /nobreak >nul
start "" "%~dp07-gateway.bat"
echo.
echo Tout est lance. Ouvrez http://localhost:8761 (Eureka) puis http://localhost:8080 (Gateway)
pause
