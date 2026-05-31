@echo off
chcp 65001 >nul

echo Building project...

where mvn >nul 2>&1
if errorlevel 1 (
    echo Maven not found!
    pause
    exit /b 1
)

cd /d "%~dp0..\server"
call mvn clean package -DskipTests -q
if errorlevel 1 (
    echo Server build failed!
    cd /d "%~dp0.."
    pause
    exit /b 1
)
cd /d "%~dp0.."
echo Server built successfully.

cd /d "%~dp0..\client"
call mvn clean package -DskipTests -q
if errorlevel 1 (
    echo Client build failed!
    cd /d "%~dp0.."
    pause
    exit /b 1
)
cd /d "%~dp0.."
echo Client built successfully.

echo Done!
pause