#!/bin/bash

echo "🚀 Starting WhatsApp E-commerce RAG Assistant..."
echo ""

# Check if .env file exists
if [ ! -f .env ]; then
    echo "⚠️  .env file not found!"
    echo "Creating .env from .env.example..."
    cp .env.example .env
    echo ""
    echo "⚠️  Please edit .env and add your API keys:"
    echo "   - GROQ_API_KEY"
    echo "   - HUGGINGFACE_API_KEY"
    echo ""
    read -p "Press Enter after you've added your API keys..."
fi

# Check if Docker is running
if ! docker info > /dev/null 2>&1; then
    echo "❌ Docker is not running. Please start Docker and try again."
    exit 1
fi

echo "📦 Starting services with Docker Compose..."
docker-compose up -d

echo ""
echo "⏳ Waiting for services to be ready..."
sleep 10

echo ""
echo "✅ Services started!"
echo ""
echo "📊 Service Status:"
echo "  - Spring Boot: http://localhost:8080"
echo "  - Waha Dashboard: http://localhost:3000"
echo "  - PostgreSQL: localhost:5432"
echo ""
echo "🔄 Generating product embeddings..."
curl -X POST http://localhost:8080/admin/generate-embeddings 2>/dev/null
echo ""
echo ""
echo "📱 Next Steps:"
echo "  1. Open http://localhost:3000 in your browser"
echo "  2. Click 'Start Session' and scan QR code with WhatsApp"
echo "  3. Send a test message to your WhatsApp number"
echo ""
echo "📝 View logs: docker-compose logs -f"
echo "🛑 Stop services: docker-compose down"
echo ""
echo "✨ Your WhatsApp bot is ready!"
