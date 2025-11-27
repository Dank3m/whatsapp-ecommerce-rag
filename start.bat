@echo off
setlocal enabledelayedexpansion

echo ========================================
echo  WhatsApp E-commerce RAG Assistant
echo ========================================
echo.

REM Check if .env file exists
if not exist .env (
    echo [WARNING] .env file not found!
    echo Creating .env from .env.example...
    copy .env.example .env >nul
    echo.
    echo [WARNING] Please edit .env and add your API keys:
    echo    - GROQ_API_KEY
    echo    - HUGGINGFACE_API_KEY
    echo.
    echo Press any key after you've added your API keys...
    pause >nul
)

REM Check if Docker is running
echo Checking if Docker is running...
docker info >nul 2>&1
if errorlevel 1 (
    echo [ERROR] Docker is not running!
    echo Please start Docker Desktop and try again.
    pause
    exit /b 1
)
echo [OK] Docker is running
echo.

REM Start services with Docker Compose
echo Starting services with Docker Compose...
docker-compose up -d
if errorlevel 1 (
    echo [ERROR] Failed to start Docker Compose
    pause
    exit /b 1
)
echo.

REM Wait for services to be ready
echo Waiting for services to be ready...
timeout /t 15 /nobreak >nul
echo.

echo ========================================
echo  Services Started Successfully!
echo ========================================
echo.
echo Service Status:
echo   - Spring Boot:  http://localhost:8080
echo   - Waha:         http://localhost:3000
echo   - PostgreSQL:   localhost:5432
echo.

REM Generate embeddings
echo Generating product embeddings...
curl -X POST http://localhost:8080/admin/generate-embeddings 2>nul
echo.
echo.

echo ========================================
echo  Next Steps:
echo ========================================
echo  1. Open http://localhost:3000 in your browser
echo  2. Click 'Start Session' and scan QR code
echo  3. Send a test message to your WhatsApp
echo.
echo View logs:    docker-compose logs -f
echo Stop services: docker-compose down
echo.
echo Your WhatsApp bot is ready!
echo.
pause
