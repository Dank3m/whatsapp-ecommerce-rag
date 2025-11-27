# Troubleshooting Guide 🔧

Common issues and their solutions for the WhatsApp E-commerce RAG Assistant.

## Table of Contents

1. [Startup Issues](#startup-issues)
2. [Database Problems](#database-problems)
3. [WhatsApp Integration](#whatsapp-integration)
4. [API Issues](#api-issues)
5. [Performance Problems](#performance-problems)
6. [Docker Issues](#docker-issues)

---

## Startup Issues

### Application Won't Start

**Problem**: Spring Boot application fails to start

**Symptoms**:
```
Error starting ApplicationContext
```

**Solutions**:

1. **Check Java Version**
   ```bash
   java -version  # Should be 17+
   ```

2. **Verify Database Connection**
   ```bash
   # Test PostgreSQL connection
   psql -h localhost -U postgres -d ecommerce_db
   ```

3. **Check Environment Variables**
   ```bash
   echo $GROQ_API_KEY
   echo $HUGGINGFACE_API_KEY
   ```

4. **View Full Logs**
   ```bash
   docker-compose logs spring-app
   # or
   tail -f /var/log/application.log
   ```

5. **Clear Maven Cache**
   ```bash
   mvn clean
   rm -rf ~/.m2/repository
   mvn package
   ```

### Port Already in Use

**Problem**: Port 8080, 5432, or 3000 already in use

**Symptoms**:
```
Port 8080 is already in use
```

**Solutions**:

1. **Find Process Using Port**
   ```bash
   # Linux/Mac
   lsof -i :8080
   
   # Windows
   netstat -ano | findstr :8080
   ```

2. **Kill Process**
   ```bash
   # Linux/Mac
   kill -9 <PID>
   
   # Windows
   taskkill /PID <PID> /F
   ```

3. **Change Port in application.properties**
   ```properties
   server.port=8081
   ```

---

## Database Problems

### pgvector Extension Missing

**Problem**: Vector operations fail

**Symptoms**:
```
ERROR: type "vector" does not exist
```

**Solutions**:

1. **Enable Extension**
   ```sql
   psql -U postgres -d ecommerce_db
   CREATE EXTENSION IF NOT EXISTS vector;
   \dx  -- List extensions
   ```

2. **Check PostgreSQL Version**
   ```bash
   psql -V  # Should be 11+
   ```

3. **Reinstall pgvector**
   ```bash
   # Using Docker
   docker run -d -p 5432:5432 \
     -e POSTGRES_PASSWORD=postgres \
     pgvector/pgvector:pg16
   ```

### Products Have No Embeddings

**Problem**: Vector search returns no results

**Symptoms**:
```
No products found
All embedding columns are NULL
```

**Solutions**:

1. **Check Embeddings**
   ```sql
   SELECT COUNT(*) FROM products WHERE embedding IS NOT NULL;
   ```

2. **Generate Embeddings**
   ```bash
   curl -X POST http://localhost:8080/admin/generate-embeddings
   ```

3. **Check HuggingFace API**
   ```bash
   curl -H "Authorization: Bearer $HUGGINGFACE_API_KEY" \
     https://api-inference.huggingface.co/models/sentence-transformers/all-MiniLM-L6-v2
   ```

4. **Manual Embedding Generation**
   ```bash
   # View logs during generation
   docker-compose logs -f spring-app
   ```

### Database Connection Failed

**Problem**: Can't connect to PostgreSQL

**Symptoms**:
```
Connection refused
Could not connect to database
```

**Solutions**:

1. **Check PostgreSQL Status**
   ```bash
   docker-compose ps postgres
   # or
   systemctl status postgresql
   ```

2. **Verify Credentials**
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/ecommerce_db
   spring.datasource.username=postgres
   spring.datasource.password=postgres
   ```

3. **Test Connection**
   ```bash
   psql -h localhost -U postgres -d ecommerce_db -c "SELECT 1;"
   ```

4. **Check Firewall**
   ```bash
   sudo ufw status
   sudo ufw allow 5432
   ```

---

## WhatsApp Integration

### QR Code Not Appearing

**Problem**: Waha dashboard doesn't show QR code

**Symptoms**:
- Waha dashboard loads but no QR code
- Session status shows "STOPPED"

**Solutions**:

1. **Check Waha Logs**
   ```bash
   docker-compose logs waha
   ```

2. **Restart Waha**
   ```bash
   docker-compose restart waha
   ```

3. **Clear Session Data**
   ```bash
   docker-compose down
   docker volume rm whatsapp-ecommerce-rag_waha_data
   docker-compose up -d
   ```

4. **Access Waha Dashboard**
   ```bash
   # Open browser
   http://localhost:3000
   ```

### Messages Not Being Received

**Problem**: Bot doesn't respond to WhatsApp messages

**Symptoms**:
- Messages sent to WhatsApp
- No response from bot
- Webhook not being called

**Solutions**:

1. **Check Session Status**
   ```bash
   curl http://localhost:8080/webhook/health
   ```

2. **Verify Webhook URL**
   ```bash
   # In docker-compose.yml
   WHATSAPP_HOOK_URL=http://spring-app:8080/webhook/whatsapp
   ```

3. **Test Webhook Manually**
   ```bash
   curl -X POST http://localhost:8080/webhook/whatsapp \
     -H "Content-Type: application/json" \
     -d '{
       "event": "message",
       "session": "default",
       "payload": {
         "id": "test",
         "from": "1234567890@c.us",
         "body": "test message",
         "type": "chat",
         "fromMe": false
       }
     }'
   ```

4. **Check Application Logs**
   ```bash
   docker-compose logs -f spring-app | grep webhook
   ```

### Messages Being Ignored

**Problem**: Bot receives but doesn't process messages

**Symptoms**:
- Webhook receives messages
- Bot doesn't respond
- No errors in logs

**Solutions**:

1. **Check Message Type**
   ```bash
   # Only text/chat messages are processed
   # Voice, images, etc. are ignored
   ```

2. **Verify Phone Number Format**
   ```bash
   # Should be: 1234567890@c.us
   # Not: +1234567890
   ```

3. **Check fromMe Flag**
   ```json
   // Bot ignores its own messages
   "fromMe": false  // Should be false for user messages
   ```

---

## API Issues

### Groq API Errors

**Problem**: LLM responses fail

**Symptoms**:
```
Groq API error: 401 Unauthorized
Rate limit exceeded
```

**Solutions**:

1. **Verify API Key**
   ```bash
   echo $GROQ_API_KEY
   ```

2. **Test API Directly**
   ```bash
   curl https://api.groq.com/openai/v1/chat/completions \
     -H "Authorization: Bearer $GROQ_API_KEY" \
     -H "Content-Type: application/json" \
     -d '{
       "model": "llama-3.1-70b-versatile",
       "messages": [{"role": "user", "content": "Hello"}]
     }'
   ```

3. **Check Rate Limits**
   - Free tier: 30 requests/min, 6000 tokens/min
   - Wait and retry

4. **Use Alternative Model**
   ```properties
   # In application.properties
   groq.model=llama-3.1-8b-instant  # Faster, higher limits
   ```

### HuggingFace Embedding Errors

**Problem**: Embedding generation fails

**Symptoms**:
```
HuggingFace API error: 503 Service Unavailable
Model is loading
```

**Solutions**:

1. **Wait for Model to Load**
   - First request may take 20-60 seconds
   - Retry after a minute

2. **Test API**
   ```bash
   curl -H "Authorization: Bearer $HUGGINGFACE_API_KEY" \
     https://api-inference.huggingface.co/models/sentence-transformers/all-MiniLM-L6-v2 \
     -d '{"inputs": "test"}'
   ```

3. **Use Alternative Endpoint**
   - Consider self-hosting the embedding model
   - Use OpenAI embeddings (paid)

---

## Performance Problems

### Slow Response Times

**Problem**: Bot takes too long to respond

**Symptoms**:
- 10+ second response times
- Timeouts

**Solutions**:

1. **Check Database Indexes**
   ```sql
   -- Verify indexes exist
   SELECT indexname FROM pg_indexes WHERE tablename = 'products';
   ```

2. **Optimize Vector Search**
   ```properties
   # Reduce number of results
   rag.max.products.return=3
   ```

3. **Add Caching**
   ```xml
   <!-- In pom.xml -->
   <dependency>
       <groupId>org.springframework.boot</groupId>
       <artifactId>spring-boot-starter-cache</artifactId>
   </dependency>
   ```

4. **Monitor API Calls**
   ```bash
   # Check logs for API latency
   grep "Groq API" logs/application.log
   ```

### High Memory Usage

**Problem**: Application consumes too much memory

**Solutions**:

1. **Increase JVM Memory**
   ```bash
   java -Xmx512m -jar app.jar
   ```

2. **Adjust Connection Pool**
   ```properties
   spring.datasource.hikari.maximum-pool-size=5
   spring.datasource.hikari.minimum-idle=2
   ```

3. **Monitor Memory**
   ```bash
   docker stats
   ```

---

## Docker Issues

### Container Won't Start

**Problem**: Docker containers fail to start

**Solutions**:

1. **Check Docker Status**
   ```bash
   docker info
   systemctl status docker
   ```

2. **View Container Logs**
   ```bash
   docker-compose logs <service-name>
   ```

3. **Recreate Containers**
   ```bash
   docker-compose down
   docker-compose up -d --force-recreate
   ```

4. **Clean Up**
   ```bash
   docker system prune -a
   docker volume prune
   ```

### Volume Permission Issues

**Problem**: Cannot write to volumes

**Solutions**:

1. **Fix Permissions**
   ```bash
   sudo chown -R $USER:$USER postgres_data/
   sudo chown -R $USER:$USER waha_data/
   ```

2. **Use Named Volumes**
   ```yaml
   # Already configured in docker-compose.yml
   volumes:
     - postgres_data:/var/lib/postgresql/data
   ```

---

## Debug Mode

Enable detailed logging:

```properties
# application.properties
logging.level.root=DEBUG
logging.level.com.ecommerce=TRACE
logging.level.org.hibernate.SQL=DEBUG
logging.level.org.hibernate.type.descriptor.sql.BasicBinder=TRACE
```

---

## Getting Help

If you're still stuck:

1. **Check Logs**
   ```bash
   docker-compose logs -f
   ```

2. **Enable Debug Mode**
3. **Review Error Messages**
4. **Search GitHub Issues**
5. **Ask for Help** with:
   - Error messages
   - Log files
   - Steps to reproduce
   - System configuration

---

## Useful Commands

```bash
# View all logs
docker-compose logs -f

# Restart specific service
docker-compose restart spring-app

# Check database
docker-compose exec postgres psql -U postgres -d ecommerce_db

# Check embeddings
curl http://localhost:8080/admin/products

# Test API
curl http://localhost:8080/webhook/health

# Monitor resources
docker stats

# Clean everything
docker-compose down -v
docker system prune -a
```

---

Remember: Most issues are configuration-related. Double-check your `.env` file and API keys! 🔑
