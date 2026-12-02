@echo off

:: ==========================================
:: PARTIE 1 - BACKEND (Spring Boot / Maven)
:: ==========================================

start "Backend Spring Boot" cmd.exe /k "cd /d %~dp0Backend && call mvnw.cmd spring-boot:run"


:: ==========================================
:: PARTIE 2 - FRONTEND (Angular / NPM)
:: ==========================================

start "Frontend Angular" cmd.exe /k "cd /d %~dp0Frontend && npm run start"

exit