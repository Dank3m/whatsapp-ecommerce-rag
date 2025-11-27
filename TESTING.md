# Testing Guide 🧪

Comprehensive testing instructions for the WhatsApp E-commerce RAG Assistant.

## Quick Test

```bash
# 1. Start the application
./start.sh

# 2. Generate embeddings
curl -X POST http://localhost:8080/admin/generate-embeddings

# 3. Test the webhook with a sample query
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "session": "default",
    "payload": {
      "id": "test-1",
      "from": "1234567890@c.us",
      "body": "Show me gaming laptops under $2000",
      "type": "chat",
      "fromMe": false
    }
  }'
```

---

## Test Scenarios

### 1. Basic Product Search

**Scenario**: User searches for laptops with specific criteria

**Test Cases**:

```bash
# Test 1: Price-based search
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "1234567890@c.us",
      "body": "I need a laptop under $800",
      "type": "chat",
      "fromMe": false
    }
  }'

# Test 2: Brand-specific search
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "1234567890@c.us",
      "body": "Show me MacBook options",
      "type": "chat",
      "fromMe": false
    }
  }'

# Test 3: Spec-based search
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "1234567890@c.us",
      "body": "Laptop with 32GB RAM and RTX graphics",
      "type": "chat",
      "fromMe": false
    }
  }'

# Test 4: Purpose-based search
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "1234567890@c.us",
      "body": "Best laptop for students",
      "type": "chat",
      "fromMe": false
    }
  }'
```

### 2. RAG Functionality

**Scenario**: Test the RAG pipeline components

**Vector Search Test**:
```sql
-- Check if embeddings exist
SELECT COUNT(*) FROM products WHERE embedding IS NOT NULL;

-- Test vector similarity
SELECT name, brand, price 
FROM products 
ORDER BY embedding <=> '[0.1, 0.2, ..., 0.1]'::vector 
LIMIT 5;
```

**Context Building Test**:
```bash
# Check if products are being retrieved correctly
docker-compose logs spring-app | grep "Found .* matching products"
```

### 3. Conversation History

**Scenario**: Test multi-turn conversations

```bash
# Turn 1
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "test-user@c.us",
      "body": "I need a gaming laptop",
      "type": "chat",
      "fromMe": false
    }
  }'

# Turn 2 (follow-up)
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "test-user@c.us",
      "body": "What about under $1500?",
      "type": "chat",
      "fromMe": false
    }
  }'

# Check conversation history in database
docker-compose exec postgres psql -U postgres -d ecommerce_db \
  -c "SELECT * FROM conversations WHERE phone_number = 'test-user@c.us' ORDER BY created_at DESC LIMIT 5;"
```

### 4. Edge Cases

**Empty Query**:
```bash
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "1234567890@c.us",
      "body": "",
      "type": "chat",
      "fromMe": false
    }
  }'
```

**Very Long Query**:
```bash
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "1234567890@c.us",
      "body": "I need a laptop that has at least 16GB of RAM, preferably 32GB, with an SSD storage of at least 512GB but I would prefer 1TB, a good graphics card like RTX 3060 or better, a screen size of around 15 inches, good for gaming and video editing, from a reputable brand like ASUS or MSI, and my budget is around $2000 but I can go up to $2500 if it is really worth it",
      "type": "chat",
      "fromMe": false
    }
  }'
```

**Non-existent Product**:
```bash
curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "1234567890@c.us",
      "body": "Show me laptops with holographic display and AI chip for $100",
      "type": "chat",
      "fromMe": false
    }
  }'
```

---

## Admin API Tests

### Product Management

**Get All Products**:
```bash
curl http://localhost:8080/admin/products
```

**Get Specific Product**:
```bash
curl http://localhost:8080/admin/products/1
```

**Add Product**:
```bash
curl -X POST http://localhost:8080/admin/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Laptop Pro",
    "brand": "TestBrand",
    "processor": "Intel Core i9-13900H",
    "ramGb": 32,
    "storageGb": 1000,
    "storageType": "SSD",
    "gpu": "NVIDIA RTX 4060",
    "screenSize": 16.0,
    "price": 2199.99,
    "description": "High-performance laptop for testing",
    "inStock": true,
    "rating": 4.8
  }'
```

**Update Product**:
```bash
curl -X PUT http://localhost:8080/admin/products/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Laptop Name",
    "brand": "Dell",
    "processor": "Intel Core i7-1365U",
    "ramGb": 16,
    "storageGb": 512,
    "storageType": "SSD",
    "gpu": "Intel Iris Xe",
    "screenSize": 14.0,
    "price": 1299.99,
    "description": "Updated description",
    "inStock": true,
    "rating": 4.5
  }'
```

**Delete Product**:
```bash
curl -X DELETE http://localhost:8080/admin/products/1
```

---

## Performance Tests

### Load Testing

```bash
# Install Apache Bench
sudo apt install apache2-utils

# Test webhook endpoint
ab -n 100 -c 10 -p test-payload.json -T application/json \
  http://localhost:8080/webhook/whatsapp
```

**test-payload.json**:
```json
{
  "event": "message",
  "payload": {
    "from": "1234567890@c.us",
    "body": "gaming laptop",
    "type": "chat",
    "fromMe": false
  }
}
```

### Response Time Test

```bash
# Measure response time
time curl -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{"event":"message","payload":{"from":"test@c.us","body":"test","type":"chat","fromMe":false}}'
```

---

## Integration Tests

### Database Integration

```sql
-- Test pgvector operations
SELECT COUNT(*) FROM products WHERE embedding IS NOT NULL;

-- Test similarity search
SELECT name, price FROM products 
ORDER BY embedding <=> (SELECT embedding FROM products WHERE id = 1)
LIMIT 5;

-- Test filters
SELECT name FROM products 
WHERE ram_gb >= 16 AND price <= 2000 AND in_stock = true;
```

### WhatsApp Integration

1. **Manual Test via Waha Dashboard**:
   - Go to http://localhost:3000
   - Send test message through API tester
   - Verify webhook receives message

2. **Actual WhatsApp Test**:
   - Scan QR code with WhatsApp
   - Send message: "Show me laptops under $1000"
   - Verify bot responds

---

## Monitoring Tests

### Health Checks

```bash
# Application health
curl http://localhost:8080/actuator/health

# WhatsApp session status
curl http://localhost:8080/webhook/health

# Admin health
curl http://localhost:8080/admin/health
```

### Database Health

```bash
# Check connection
docker-compose exec postgres pg_isready -U postgres

# Check database size
docker-compose exec postgres psql -U postgres -d ecommerce_db \
  -c "SELECT pg_size_pretty(pg_database_size('ecommerce_db'));"

# Check active connections
docker-compose exec postgres psql -U postgres -d ecommerce_db \
  -c "SELECT count(*) FROM pg_stat_activity;"
```

---

## Automated Test Script

Create `test.sh`:

```bash
#!/bin/bash

echo "🧪 Running Automated Tests..."
echo ""

# Test 1: Health checks
echo "1. Health Checks"
curl -s http://localhost:8080/webhook/health && echo " ✅ WhatsApp webhook healthy"
curl -s http://localhost:8080/admin/health && echo " ✅ Admin API healthy"
echo ""

# Test 2: Database connection
echo "2. Database Connection"
docker-compose exec -T postgres psql -U postgres -d ecommerce_db -c "SELECT 1;" > /dev/null 2>&1 && echo " ✅ Database connected"
echo ""

# Test 3: Products with embeddings
echo "3. Product Embeddings"
EMBEDDED=$(docker-compose exec -T postgres psql -U postgres -d ecommerce_db -t -c "SELECT COUNT(*) FROM products WHERE embedding IS NOT NULL;")
echo " Products with embeddings: $EMBEDDED"
if [ "$EMBEDDED" -gt 0 ]; then echo " ✅ Embeddings exist"; else echo " ❌ No embeddings"; fi
echo ""

# Test 4: Sample query
echo "4. Sample Query Test"
RESPONSE=$(curl -s -X POST http://localhost:8080/webhook/whatsapp \
  -H "Content-Type: application/json" \
  -d '{
    "event": "message",
    "payload": {
      "from": "test@c.us",
      "body": "gaming laptop",
      "type": "chat",
      "fromMe": false
    }
  }')
if [ "$RESPONSE" = "Message received" ]; then echo " ✅ Query processed"; else echo " ❌ Query failed"; fi
echo ""

echo "✨ Tests Complete!"
```

Make it executable:
```bash
chmod +x test.sh
./test.sh
```

---

## Expected Results

### Successful Response Example

When you send "gaming laptop under $1500", you should receive:

```
Here are my top recommendations:

🔹 HP Pavilion Gaming 15
💻 Brand: HP
⚡ Processor: AMD Ryzen 7 5800H
🧠 RAM: 16GB
💾 Storage: 512GB SSD
🎮 GPU: NVIDIA RTX 3050
📐 Screen: 15.6"
💵 Price: $899.99
⭐ Rating: 4.3/5

---

🔹 MSI Katana GF66
💻 Brand: MSI
⚡ Processor: Intel Core i7-12650H
🧠 RAM: 16GB
💾 Storage: 512GB SSD
🎮 GPU: NVIDIA RTX 3060
📐 Screen: 15.6"
💵 Price: $1199.99
⭐ Rating: 4.4/5

Want more details on any of these? Just ask! 😊
```

---

## Debugging Failed Tests

### Enable Debug Logging

```properties
# application.properties
logging.level.root=DEBUG
logging.level.com.ecommerce=TRACE
```

### Check Component Status

```bash
# Check all services
docker-compose ps

# Check logs for errors
docker-compose logs spring-app | grep ERROR
docker-compose logs spring-app | grep Exception
```

### Verify Data Flow

```bash
# 1. Check product count
curl -s http://localhost:8080/admin/products | jq length

# 2. Check embedding count
docker-compose exec -T postgres psql -U postgres -d ecommerce_db \
  -c "SELECT COUNT(*) FROM products WHERE embedding IS NOT NULL;"

# 3. Check conversation count
docker-compose exec -T postgres psql -U postgres -d ecommerce_db \
  -c "SELECT COUNT(*) FROM conversations;"
```

---

## Using Postman Collection

1. Import `postman_collection.json`
2. Run entire collection
3. Review results

---

## Continuous Testing

Set up automated testing with cron:

```bash
# Edit crontab
crontab -e

# Add line to run tests every hour
0 * * * * /path/to/test.sh >> /var/log/rag-tests.log 2>&1
```

---

Remember: Always test in a non-production environment first! 🚀
