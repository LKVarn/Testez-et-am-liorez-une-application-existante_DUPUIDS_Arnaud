@echo off

:: ==========================================
:: PARTIE 1 - BACKEND (Spring Boot / Maven)
:: ==========================================

start "Backend Spring Boot" cmd /k "cd /d ""E:\Github\OC_Project2\MyRepo\BackEnd_Project2"" && .\mvnw.cmd spring-boot:run"


:: ==========================================
:: PARTIE 2 - FRONTEND (Angular / NPM)
:: ==========================================

start "Frontend Angular" cmd /k "cd /d ""E:\Github\OC_Project2\MyRepo\FrontEnd_Project2"" && npm run start"

exit