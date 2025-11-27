# WhatsApp E-commerce RAG Assistant - Startup Script (PowerShell)
# Run with: .\start.ps1

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " WhatsApp E-commerce RAG Assistant" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# Check if .env file exists
if (-not (Test-Path ".env")) {
    Write-Host "[WARNING] .env file not found!" -ForegroundColor Yellow
    Write-Host "Creating .env from .env.example..." -ForegroundColor Yellow
    Copy-Item ".env.example" ".env"
    Write-Host ""
    Write-Host "[WARNING] Please edit .env and add your API keys:" -ForegroundColor Yellow
    Write-Host "   - GROQ_API_KEY" -ForegroundColor Yellow
    Write-Host "   - HUGGINGFACE_API_KEY" -ForegroundColor Yellow
    Write-Host ""
    Read-Host "Press Enter after you've added your API keys"
}

# Check if Docker is running
Write-Host "Checking if Docker is running..." -ForegroundColor White
try {
    $dockerInfo = docker info 2>&1
    if ($LASTEXITCODE -ne 0) {
        throw "Docker is not running"
    }
    Write-Host "[OK] Docker is running" -ForegroundColor Green
    Write-Host ""
} catch {
    Write-Host "[ERROR] Docker is not running!" -ForegroundColor Red
    Write-Host "Please start Docker Desktop and try again." -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}

# Start services with Docker Compose
Write-Host "Starting services with Docker Compose..." -ForegroundColor White
docker-compose up -d
if ($LASTEXITCODE -ne 0) {
    Write-Host "[ERROR] Failed to start Docker Compose" -ForegroundColor Red
    Read-Host "Press Enter to exit"
    exit 1
}
Write-Host ""

# Wait for services to be ready
Write-Host "Waiting for services to be ready..." -ForegroundColor White
Start-Sleep -Seconds 15
Write-Host ""

Write-Host "========================================" -ForegroundColor Green
Write-Host " Services Started Successfully!" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""
Write-Host "Service Status:" -ForegroundColor White
Write-Host "  - Spring Boot:  http://localhost:8080" -ForegroundColor Cyan
Write-Host "  - Waha:         http://localhost:3000" -ForegroundColor Cyan
Write-Host "  - PostgreSQL:   localhost:5432" -ForegroundColor Cyan
Write-Host ""

# Generate embeddings
Write-Host "Generating product embeddings..." -ForegroundColor White
try {
    $response = Invoke-WebRequest -Uri "http://localhost:8080/admin/generate-embeddings" -Method POST -ErrorAction SilentlyContinue
    Write-Host "[OK] Embeddings generated" -ForegroundColor Green
} catch {
    Write-Host "[WARNING] Could not generate embeddings yet (service may still be starting)" -ForegroundColor Yellow
    Write-Host "You can manually run: curl -X POST http://localhost:8080/admin/generate-embeddings" -ForegroundColor Yellow
}
Write-Host ""
Write-Host ""

Write-Host "========================================" -ForegroundColor Cyan
Write-Host " Next Steps:" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  1. Open http://localhost:3000 in your browser" -ForegroundColor White
Write-Host "  2. Click 'Start Session' and scan QR code with WhatsApp" -ForegroundColor White
Write-Host "  3. Send a test message to your WhatsApp number" -ForegroundColor White
Write-Host ""
Write-Host "Useful Commands:" -ForegroundColor Yellow
Write-Host "  View logs:     docker-compose logs -f" -ForegroundColor Gray
Write-Host "  Stop services: docker-compose down" -ForegroundColor Gray
Write-Host ""
Write-Host "Your WhatsApp bot is ready!" -ForegroundColor Green -BackgroundColor Black
Write-Host ""
Read-Host "Press Enter to close this window"
