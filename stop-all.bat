@echo off
setlocal

echo Stopping subjectProjection services...

for %%P in (5173 5174 3000 3306 33060) do (
  for /f "tokens=5" %%A in ('netstat -ano ^| findstr LISTENING ^| findstr :%%P') do (
    echo Killing process %%A on port %%P
    taskkill /PID %%A /F >nul 2>nul
  )
)

echo.
echo Done. Current port status:
for %%P in (5173 5174 3000 3306) do (
  echo PORT %%P
  netstat -ano | findstr LISTENING | findstr :%%P
)

echo.
pause
