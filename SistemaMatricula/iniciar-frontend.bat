@echo off
REM Liga o front-end (React + Vite) a partir da pasta certa.
REM Basta dar duplo-clique neste arquivo ou rodar: .\iniciar-frontend.bat
cd /d "%~dp0frontend"
if not exist node_modules (
  echo Instalando dependencias pela primeira vez...
  call npm install
)
call npm run dev
pause
