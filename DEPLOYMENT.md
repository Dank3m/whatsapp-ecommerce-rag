# Deployment Guide 🚀

This guide covers deploying the WhatsApp E-commerce RAG Assistant to various platforms.

## Table of Contents

1. [Local Development](#local-development)
2. [Docker Deployment](#docker-deployment)
3. [Cloud Platforms](#cloud-platforms)
   - [Railway](#railway)
   - [DigitalOcean](#digitalocean)
   - [AWS](#aws)
   - [Google Cloud](#google-cloud)
4. [Production Checklist](#production-checklist)

---

## Local Development

### Quick Start

```bash
# 1. Clone and navigate to project
git clone <repo-url>
cd whatsapp-ecommerce-rag

# 2. Set up environment variables
cp .env.example .env
# Edit .env and add your API keys

# 3. Run startup script
./start.sh
```

### Manual Setup

```bash
# Start PostgreSQL
docker run -d -p 5432:5432 \
  -e POSTGRES_DB=ecommerce_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  pgvector/pgvector:pg16

# Start Waha
docker run -d -p 3000:3000 \
  -e WHATSAPP_HOOK_URL=http://localhost:8080/webhook/whatsapp \
  devlikeapro/waha

# Build and run Spring Boot
mvn clean package
java -jar target/whatsapp-rag-assistant-1.0.0.jar
```

---

## Docker Deployment

### Using Docker Compose

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down

# Stop and remove volumes
docker-compose down -v
```

### Individual Docker Commands

```bash
# Build Spring Boot image
docker build -t whatsapp-rag-assistant .

# Run with custom network
docker network create app-network

docker run -d --name postgres \
  --network app-network \
  -e POSTGRES_DB=ecommerce_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -p 5432:5432 \
  pgvector/pgvector:pg16

docker run -d --name waha \
  --network app-network \
  -e WHATSAPP_HOOK_URL=http://spring-app:8080/webhook/whatsapp \
  -p 3000:3000 \
  devlikeapro/waha

docker run -d --name spring-app \
  --network app-network \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/ecommerce_db \
  -e GROQ_API_KEY=your-key \
  -e HUGGINGFACE_API_KEY=your-key \
  -p 8080:8080 \
  whatsapp-rag-assistant
```

---

## Cloud Platforms

### Railway

Railway offers easy deployment with automatic builds from GitHub.

#### Steps:

1. **Prepare Your Repository**
   ```bash
   git init
   git add .
   git commit -m "Initial commit"
   git remote add origin <your-github-repo>
   git push -u origin main
   ```

2. **Deploy to Railway**
   - Go to [railway.app](https://railway.app)
   - Click "New Project" → "Deploy from GitHub repo"
   - Select your repository
   - Railway will detect the Dockerfile automatically

3. **Add Services**
   - Add PostgreSQL: Click "+ New" → "Database" → "PostgreSQL"
   - Add Environment Variables:
     ```
     GROQ_API_KEY=your-key
     HUGGINGFACE_API_KEY=your-key
     SPRING_DATASOURCE_URL=${{Postgres.DATABASE_URL}}
     ```

4. **Enable pgvector**
   - In PostgreSQL service, go to "Data" tab
   - Run: `CREATE EXTENSION vector;`

5. **Deploy Waha Separately**
   - Use a separate service or external hosting
   - Update webhook URL to your Railway app URL

#### Cost: ~$5-10/month (with PostgreSQL)

---

### DigitalOcean

Deploy using DigitalOcean Droplets or App Platform.

#### Option A: Droplet (VPS)

1. **Create Droplet**
   ```bash
   # Create Ubuntu 22.04 droplet ($6/month)
   # SSH into droplet
   ssh root@your-droplet-ip
   ```

2. **Install Docker**
   ```bash
   curl -fsSL https://get.docker.com -o get-docker.sh
   sh get-docker.sh
   ```

3. **Install Docker Compose**
   ```bash
   sudo curl -L "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" \
     -o /usr/local/bin/docker-compose
   sudo chmod +x /usr/local/bin/docker-compose
   ```

4. **Deploy Application**
   ```bash
   git clone <your-repo>
   cd whatsapp-ecommerce-rag
   
   # Create .env file
   nano .env
   # Add your API keys
   
   # Start services
   docker-compose up -d
   ```

5. **Set Up Firewall**
   ```bash
   ufw allow 80
   ufw allow 443
   ufw allow 8080
   ufw allow 3000
   ufw enable
   ```

6. **Optional: Set Up Nginx Reverse Proxy**
   ```nginx
   server {
       listen 80;
       server_name your-domain.com;
       
       location / {
           proxy_pass http://localhost:8080;
           proxy_set_header Host $host;
           proxy_set_header X-Real-IP $remote_addr;
       }
   }
   ```

#### Option B: App Platform

1. Push code to GitHub
2. Go to DigitalOcean App Platform
3. Create new app from GitHub
4. Add managed PostgreSQL database
5. Configure environment variables
6. Deploy

#### Cost: $6-12/month (Droplet) or $12-25/month (App Platform)

---

### AWS

Deploy using EC2, RDS, and ECS.

#### Using EC2 + RDS

1. **Launch EC2 Instance**
   - Instance type: t3.small or t3.medium
   - OS: Ubuntu 22.04
   - Security group: Allow ports 80, 443, 8080

2. **Create RDS PostgreSQL**
   - Engine: PostgreSQL 16
   - Instance class: db.t3.micro (free tier eligible)
   - Enable public access (or use VPC)
   - Note: Enable pgvector extension via RDS parameter groups

3. **SSH to EC2 and Deploy**
   ```bash
   ssh -i your-key.pem ubuntu@ec2-instance
   
   # Install Docker
   sudo apt update
   sudo apt install docker.io docker-compose
   
   # Clone and deploy
   git clone <repo>
   cd whatsapp-ecommerce-rag
   
   # Update .env with RDS endpoint
   nano .env
   
   # Deploy
   docker-compose up -d
   ```

4. **Set Up Application Load Balancer (Optional)**
   - Create ALB pointing to EC2 instance
   - Configure SSL certificate with ACM

#### Using ECS (Elastic Container Service)

1. Push Docker image to ECR
2. Create ECS cluster
3. Define task with your container
4. Create service with load balancer
5. Connect to RDS

#### Cost: $10-50/month (depending on instance sizes)

---

### Google Cloud Platform

Deploy using Cloud Run, Cloud SQL, and Compute Engine.

#### Using Cloud Run + Cloud SQL

1. **Create Cloud SQL Instance**
   ```bash
   gcloud sql instances create ecommerce-db \
     --database-version=POSTGRES_16 \
     --tier=db-f1-micro \
     --region=us-central1
   
   # Create database
   gcloud sql databases create ecommerce_db \
     --instance=ecommerce-db
   ```

2. **Build and Push Container**
   ```bash
   gcloud builds submit --tag gcr.io/your-project/whatsapp-rag
   ```

3. **Deploy to Cloud Run**
   ```bash
   gcloud run deploy whatsapp-rag \
     --image gcr.io/your-project/whatsapp-rag \
     --platform managed \
     --region us-central1 \
     --set-env-vars GROQ_API_KEY=your-key \
     --set-env-vars HUGGINGFACE_API_KEY=your-key \
     --add-cloudsql-instances your-project:us-central1:ecommerce-db
   ```

4. **Deploy Waha Separately**
   - Use Compute Engine VM or separate Cloud Run service

#### Cost: $5-15/month (with free tier credits)

---

## Production Checklist

### Security

- [ ] Use environment variables for all secrets
- [ ] Enable HTTPS/SSL
- [ ] Set up firewall rules
- [ ] Use managed database with backups
- [ ] Implement rate limiting
- [ ] Add authentication for admin endpoints
- [ ] Keep dependencies updated

### Performance

- [ ] Enable database connection pooling
- [ ] Add Redis for caching
- [ ] Use CDN for static assets
- [ ] Monitor API rate limits (Groq, HuggingFace)
- [ ] Optimize database queries
- [ ] Scale horizontally with load balancer

### Monitoring

- [ ] Set up application logging
- [ ] Configure error tracking (Sentry)
- [ ] Monitor API usage and costs
- [ ] Set up uptime monitoring
- [ ] Track response times
- [ ] Monitor database performance

### Backup & Recovery

- [ ] Enable automated database backups
- [ ] Document recovery procedures
- [ ] Test disaster recovery plan
- [ ] Version control for schema changes

### Configuration

```properties
# Production application.properties

# Database
spring.datasource.url=jdbc:postgresql://production-db:5432/ecommerce_db
spring.jpa.hibernate.ddl-auto=validate  # Don't auto-create in production

# Logging
logging.level.root=WARN
logging.level.com.ecommerce=INFO
logging.file.name=/var/log/app/application.log

# Security
server.port=8080
server.ssl.enabled=true  # If using SSL

# Pool sizes
spring.datasource.hikari.maximum-pool-size=10
spring.datasource.hikari.minimum-idle=5
```

---

## Estimated Monthly Costs

| Platform | Configuration | Cost |
|----------|--------------|------|
| **Railway** | Hobby Plan + PostgreSQL | $5-10 |
| **DigitalOcean** | Basic Droplet + Managed DB | $18-30 |
| **AWS** | t3.micro EC2 + db.t3.micro RDS | $20-40 |
| **GCP** | Cloud Run + Cloud SQL | $10-25 |
| **Self-Hosted** | VPS (Hetzner, etc.) | $5-15 |

### Free Tier Options

- **Railway**: $5 credit/month (limited)
- **AWS**: 12 months free tier (t2.micro, db.t2.micro)
- **GCP**: $300 credit for 90 days
- **Azure**: $200 credit for 30 days

---

## Scaling Considerations

### Horizontal Scaling

```yaml
# docker-compose.yml for load balancing
services:
  nginx:
    image: nginx
    ports:
      - "80:80"
    volumes:
      - ./nginx.conf:/etc/nginx/nginx.conf
  
  app1:
    build: .
    environment:
      - INSTANCE_ID=1
  
  app2:
    build: .
    environment:
      - INSTANCE_ID=2
```

### Vertical Scaling

- Increase EC2/Droplet instance size
- Add more RAM and CPU
- Upgrade database instance class

---

## Support

For deployment issues:
1. Check application logs
2. Verify environment variables
3. Test database connectivity
4. Ensure API keys are valid
5. Check firewall rules

---

Happy Deploying! 🎉
