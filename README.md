# WhatsApp E-commerce RAG Assistant 🛍️💬

An AI-powered WhatsApp chatbot that helps users find laptops using Retrieval-Augmented Generation (RAG) with vector similarity search.

## 🚀 Features

- **RAG-powered product search** using pgvector for semantic similarity
- **Natural language understanding** to extract product specifications
- **Smart recommendations** based on user requirements
- **WhatsApp integration** via Waha (free, self-hosted)
- **Conversation history** for context-aware responses
- **Real-time vector search** with PostgreSQL + pgvector
- **High-quality LLM** via Groq (llama-3.1-70b-versatile)

## 🏗️ Architecture

```
User (WhatsApp) 
    ↓
Waha Container (WhatsApp Gateway)
    ↓
Spring Boot Backend
    ├── RAG Service (Core Logic)
    ├── Groq Service (LLM Integration)
    ├── Embedding Service (Vector Generation)
    └── Product Service (Search & Filtering)
    ↓
PostgreSQL + pgvector
```

## 📋 Prerequisites

1. **Java 17+**
2. **Maven 3.6+**
3. **Docker & Docker Compose**
4. **Groq API Key** - Get free at https://console.groq.com
5. **HuggingFace API Key** - Get free at https://huggingface.co/settings/tokens
6. **WhatsApp Account** (for Waha)

## 🔧 Setup Instructions

> **Windows Users**: See [WINDOWS_SETUP.md](WINDOWS_SETUP.md) for detailed Windows instructions and use `start.bat` or `start.ps1` instead of `start.sh`

### 1. Clone the Repository

```bash
git clone <your-repo-url>
cd whatsapp-ecommerce-rag
```

### 2. Configure Environment Variables

```bash
cp .env.example .env
```

Edit `.env` and add your API keys:

```env
GROQ_API_KEY=your-groq-api-key-here
HUGGINGFACE_API_KEY=your-huggingface-api-key-here
```

### 3. Start with Docker Compose (Recommended)

```bash
# Start all services (PostgreSQL, Waha, Spring Boot)
docker-compose up -d

# Check logs
docker-compose logs -f spring-app
```

This will start:
- PostgreSQL with pgvector on port `5432`
- Waha WhatsApp API on port `3000`
- Spring Boot application on port `8080`

### 4. Initialize Database

The database schema will be automatically created on startup. The sample products are included in `schema.sql`.

### 5. Generate Product Embeddings

After the application starts, generate embeddings for all products:

```bash
curl -X POST http://localhost:8080/admin/generate-embeddings
```

This will create vector embeddings for semantic search.

### 6. Connect WhatsApp to Waha

1. Open Waha dashboard: http://localhost:3000
2. Click "Start Session"
3. Scan the QR code with your WhatsApp
4. Wait for connection status to show "WORKING"

### 7. Test the Application

Send a message to your WhatsApp number:

```
"I need a gaming laptop under $1500 with 16GB RAM"
```

The bot should respond with relevant recommendations!

## 🛠️ Manual Setup (Without Docker)

### 1. Install PostgreSQL with pgvector

```bash
# On Ubuntu
sudo apt install postgresql postgresql-contrib
sudo -u postgres psql -c "CREATE EXTENSION vector;"

# Create database
sudo -u postgres createdb ecommerce_db

# Run schema
psql -U postgres -d ecommerce_db -f src/main/resources/schema.sql
```

### 2. Update application.properties

Edit `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce_db
groq.api.key=your-groq-api-key
huggingface.api.key=your-huggingface-api-key
waha.api.url=http://localhost:3000/api
```

### 3. Build and Run

```bash
mvn clean package
java -jar target/whatsapp-rag-assistant-1.0.0.jar
```

### 4. Run Waha Separately

```bash
docker run -d -p 3000:3000 \
  -e WHATSAPP_HOOK_URL=http://localhost:8080/webhook/whatsapp \
  -v waha_data:/app/.sessions \
  devlikeapro/waha
```

## 📚 API Endpoints

### Public Endpoints

- **POST** `/webhook/whatsapp` - WhatsApp webhook (receives messages)
- **GET** `/webhook/health` - Check WhatsApp session status

### Admin Endpoints

- **POST** `/admin/generate-embeddings` - Generate embeddings for products
- **GET** `/admin/products` - List all products
- **GET** `/admin/products/{id}` - Get specific product
- **POST** `/admin/products` - Add new product
- **PUT** `/admin/products/{id}` - Update product
- **DELETE** `/admin/products/{id}` - Delete product

## 💬 Example Queries

Users can ask natural language questions:

```
"Show me gaming laptops under $2000"
"I need a MacBook for video editing"
"Laptops with 32GB RAM and RTX 3060"
"Best laptop for students under $600"
"Lenovo laptop with SSD"
```

## 🗄️ Database Schema

### Products Table
- `id` - Primary key
- `name` - Product name
- `brand` - Manufacturer
- `processor` - CPU model
- `ram_gb` - RAM in GB
- `storage_gb` - Storage capacity
- `storage_type` - SSD/HDD
- `gpu` - Graphics card
- `screen_size` - Display size
- `price` - Price in USD
- `description` - Product description
- `embedding` - Vector (384 dimensions)
- `in_stock` - Availability
- `rating` - Customer rating

### Conversations Table
- Stores chat history for context
- Links to phone numbers
- Tracks user queries and bot responses

## 🔍 How RAG Works

1. **User Query** → "I need a gaming laptop under $1500"
2. **Spec Extraction** → Groq LLM extracts: `{max_price: 1500, purpose: "gaming"}`
3. **Embedding Generation** → HuggingFace creates query vector
4. **Vector Search** → pgvector finds similar products using cosine similarity
5. **Context Building** → Top products formatted as context
6. **Response Generation** → Groq generates natural response with recommendations
7. **WhatsApp Delivery** → Waha sends formatted message

## 🎯 Tech Stack

| Component | Technology |
|-----------|-----------|
| Backend | Spring Boot 3.2 |
| Language | Java 17 |
| Database | PostgreSQL 16 |
| Vector Store | pgvector |
| LLM | Groq (llama-3.1-70b) |
| Embeddings | HuggingFace (all-MiniLM-L6-v2) |
| WhatsApp API | Waha (self-hosted) |
| Build Tool | Maven |
| Containerization | Docker Compose |

## 🚀 Deployment

### Deploy to Cloud

#### Option 1: Deploy to Railway

1. Push code to GitHub
2. Go to https://railway.app
3. Import your repository
4. Add environment variables (GROQ_API_KEY, HUGGINGFACE_API_KEY)
5. Deploy!

#### Option 2: Deploy to DigitalOcean

```bash
# Create droplet (Ubuntu 22.04)
# SSH into server
git clone <your-repo>
cd whatsapp-ecommerce-rag

# Install Docker
curl -fsSL https://get.docker.com -o get-docker.sh
sh get-docker.sh

# Run application
docker-compose up -d
```

### Production Considerations

1. **Environment Variables**: Use secrets management
2. **Database**: Use managed PostgreSQL (AWS RDS, DigitalOcean)
3. **SSL/TLS**: Configure HTTPS with Let's Encrypt
4. **Rate Limiting**: Add rate limiting for API calls
5. **Monitoring**: Set up logging and monitoring
6. **Scaling**: Use Redis for caching, load balancer for multiple instances

## 🔒 Security

- API keys stored in environment variables
- Database credentials not hardcoded
- Input validation on all endpoints
- Rate limiting recommended for production
- HTTPS recommended for webhooks

## 📊 Monitoring

Check application health:

```bash
# Application health
curl http://localhost:8080/actuator/health

# WhatsApp session status
curl http://localhost:8080/webhook/health

# Database connection
docker-compose exec postgres psql -U postgres -d ecommerce_db -c "SELECT COUNT(*) FROM products;"
```

## 🐛 Troubleshooting

### Issue: Embeddings not generating

```bash
# Check HuggingFace API key
curl -H "Authorization: Bearer $HUGGINGFACE_API_KEY" \
  https://api-inference.huggingface.co/models/sentence-transformers/all-MiniLM-L6-v2
```

### Issue: WhatsApp not connecting

1. Check Waha logs: `docker-compose logs waha`
2. Ensure QR code was scanned
3. Verify webhook URL is accessible

### Issue: Products not found

```bash
# Verify embeddings exist
docker-compose exec postgres psql -U postgres -d ecommerce_db \
  -c "SELECT COUNT(*) FROM products WHERE embedding IS NOT NULL;"
```

## 📝 Adding New Products

### Via Admin API

```bash
curl -X POST http://localhost:8080/admin/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "New Laptop",
    "brand": "Dell",
    "processor": "Intel Core i7",
    "ramGb": 16,
    "storageGb": 512,
    "storageType": "SSD",
    "gpu": "NVIDIA RTX 3050",
    "screenSize": 15.6,
    "price": 1299.99,
    "description": "Great for productivity",
    "inStock": true,
    "rating": 4.5
  }'

# Then generate embedding
curl -X POST http://localhost:8080/admin/generate-embeddings
```

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Submit a pull request

## 📄 License

MIT License - feel free to use this project for your own purposes!

## 🙋 Support

For issues or questions:
1. Check the troubleshooting section
2. Review application logs: `docker-compose logs -f`
3. Open an issue on GitHub

## 🎉 Acknowledgments

- Groq for fast LLM inference
- pgvector for vector similarity search
- Waha for free WhatsApp integration
- HuggingFace for embedding models

---

Built with ❤️ using Spring Boot, PostgreSQL, and AI
