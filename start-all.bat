@echo off
setlocal

set "ROOT=%~dp0"
set "MYSQL_BIN=C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe"
set "MYSQL_DATA=%ROOT%mysql-data"

if exist "%ROOT%.env" (
  echo Loading environment variables from .env...
  for /f "usebackq tokens=1,* delims==" %%A in ("%ROOT%.env") do (
    if not "%%A"=="" set "%%A=%%B"
  )
)

echo Starting MySQL...
if not exist "%MYSQL_BIN%" (
  echo MySQL executable not found: %MYSQL_BIN%
  pause
  exit /b 1
)
start "subjectProjection MySQL" cmd /k ""%MYSQL_BIN%" --datadir="%MYSQL_DATA%" --port=3306 --bind-address=127.0.0.1 --console"

echo Waiting for MySQL to initialize...
timeout /t 5 /nobreak >nul

echo Starting backend...
start "subjectProjection Backend" cmd /k "cd /d ""%ROOT%"" && npm run start:backend"

echo Waiting for backend to initialize...
timeout /t 8 /nobreak >nul

echo Starting frontend...
start "subjectProjection Frontend" cmd /k "cd /d ""%ROOT%"" && npm run start:frontend"

echo Starting attendance terminal...
start "subjectProjection Attendance" cmd /k "cd /d ""%ROOT%"" && npm run start:attendance"

echo.
echo All services are starting.
echo Frontend:   http://localhost:5173
echo Attendance: http://localhost:5174
echo Backend:    http://localhost:3000
echo MySQL:      127.0.0.1:3306
echo.
pause
