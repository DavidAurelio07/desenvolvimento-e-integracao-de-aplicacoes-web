@echo off
REM Liga o back-end (Spring Boot) a partir da pasta certa.
REM Basta dar duplo-clique neste arquivo ou rodar: .\iniciar-backend.bat
cd /d "%~dp0backend\sistema-matriculas"
call mvnw.cmd spring-boot:run
pause
