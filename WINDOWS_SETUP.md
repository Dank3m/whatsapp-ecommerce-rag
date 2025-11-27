# Windows Setup Guide 🪟

Complete guide for running the WhatsApp E-commerce RAG Assistant on Windows.

## Prerequisites

### 1. Install Docker Desktop for Windows

1. Download from: https://www.docker.com/products/docker-desktop
2. Install Docker Desktop
3. Restart your computer
4. Start Docker Desktop
5. Verify installation:
   ```cmd
   docker --version
   docker-compose --version
   ```

### 2. Install Git (Optional but Recommended)

Download from: https://git-scm.com/download/win

### 3. Get API Keys

- **Groq API Key**: https://console.groq.com
- **HuggingFace API Key**: https://huggingface.co/settings/tokens

## Quick Start

### Option 1: Using Batch File (Easiest)

1. **Open Command Prompt**
   - Press `Win + R`
   - Type `cmd` and press Enter

2. **Navigate to project directory**
   ```cmd
   cd C:\path\to\whatsapp-ecommerce-rag
   ```

3. **Run the startup script**
   ```cmd
   start.bat
   ```

4. **Follow the prompts**
   - The script will create `.env` if it doesn't exist
   - Edit `.env` with Notepad and add your API keys
   - Press any key to continue

### Option 2: Using PowerShell (Recommended)

1. **Open PowerShell as Administrator**
   - Press `Win + X`
   - Select "Windows PowerShell (Admin)"

2. **Allow script execution (first time only)**
   ```powershell
   Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
   ```

3. **Navigate to project directory**
   ```powershell
   cd C:\path\to\whatsapp-ecommerce-rag
   ```

4. **Run the startup script**
   ```powershell
   .\start.ps1
   ```

### Option 3: Manual Setup

1. **Create .env file**
   ```cmd
   copy .env.example .env
   notepad .env
   ```
   Add your API keys:
   ```
   GROQ_API_KEY=your-groq-api-key-here
   HUGGINGFACE_API_KEY=your-huggingface-api-key-here
   ```

2. **Start Docker services**
   ```cmd
   docker-compose up -d
   ```

3. **Wait for services (about 15 seconds)**
   ```cmd
   timeout /t 15
   ```

4. **Generate embeddings**
   ```cmd
   curl -X POST http://localhost:8080/admin/generate-embeddings
   ```
   
   If `curl` is not found, use PowerShell:
   ```powershell
   Invoke-WebRequest -Uri http://localhost:8080/admin/generate-embeddings -Method POST
   ```

## Troubleshooting Windows Issues

### PowerShell Execution Policy Error

**Error**: "cannot be loaded because running scripts is disabled"

**Solution**:
```powershell
# Run PowerShell as Administrator
Set-ExecutionPolicy -ExecutionPolicy RemoteSigned -Scope CurrentUser
```

### Docker Desktop Not Running

**Error**: "Docker is not running"

**Solution**:
1. Open Docker Desktop from Start Menu
2. Wait for Docker to fully start (icon in system tray)
3. Try again

### Port Already in Use

**Error**: "port is already allocated"

**Solution**:
```cmd
# Find process using port
netstat -ano | findstr :8080

# Kill the process (replace PID with actual number)
taskkill /PID <PID> /F
```

### curl Command Not Found

**Error**: "'curl' is not recognized"

**Solutions**:

1. **Use PowerShell instead** (has Invoke-WebRequest)
2. **Install curl**:
   - Windows 10 1803+ has curl built-in
   - Update Windows or install Git (includes curl)
3. **Use alternative**:
   ```powershell
   # In PowerShell
   Invoke-WebRequest -Uri http://localhost:8080/admin/generate-embeddings -Method POST
   ```

### Line Ending Issues

**Error**: Scripts don't work properly

**Solution**: Convert line endings to Windows format
```cmd
# Using Notepad++: Edit → EOL Conversion → Windows (CRLF)
# Or download dos2unix and run:
dos2unix start.bat
```

## Running the Application

### Start Services

**Command Prompt**:
```cmd
start.bat
```

**PowerShell**:
```powershell
.\start.ps1
```

**Manual**:
```cmd
docker-compose up -d
```

### Stop Services

```cmd
docker-compose down
```

### View Logs

```cmd
docker-compose logs -f
```

To exit logs view, press `Ctrl + C`

### Restart Services

```cmd
docker-compose restart
```

## Accessing Services

Once started, open in your browser:

- **Waha Dashboard**: http://localhost:3000
- **Spring Boot API**: http://localhost:8080
- **Admin API**: http://localhost:8080/admin/health

## Connect WhatsApp

1. Open http://localhost:3000 in your browser
2. Click "Start Session"
3. QR code will appear
4. Open WhatsApp on your phone
5. Go to Settings → Linked Devices → Link a Device
6. Scan the QR code
7. Wait for status to show "WORKING"

## Testing

### Test via Command Prompt

```cmd
curl -X POST http://localhost:8080/webhook/whatsapp ^
  -H "Content-Type: application/json" ^
  -d "{\"event\":\"message\",\"payload\":{\"from\":\"test@c.us\",\"body\":\"gaming laptop\",\"type\":\"chat\",\"fromMe\":false}}"
```

### Test via PowerShell

```powershell
$body = @{
    event = "message"
    payload = @{
        from = "test@c.us"
        body = "gaming laptop"
        type = "chat"
        fromMe = $false
    }
} | ConvertTo-Json

Invoke-WebRequest -Uri http://localhost:8080/webhook/whatsapp `
    -Method POST `
    -ContentType "application/json" `
    -Body $body
```

### Test via Actual WhatsApp

Send message to your WhatsApp number:
```
I need a gaming laptop under $1500
```

## Managing Products

### View all products

```cmd
curl http://localhost:8080/admin/products
```

### Add a product

Create a file `product.json`:
```json
{
  "name": "New Laptop",
  "brand": "Dell",
  "processor": "Intel Core i7",
  "ramGb": 16,
  "storageGb": 512,
  "storageType": "SSD",
  "gpu": "NVIDIA RTX 3050",
  "screenSize": 15.6,
  "price": 1299.99,
  "description": "Great laptop",
  "inStock": true,
  "rating": 4.5
}
```

Then:
```cmd
curl -X POST http://localhost:8080/admin/products ^
  -H "Content-Type: application/json" ^
  -d @product.json
```

## Database Access

### Using Command Line

```cmd
docker-compose exec postgres psql -U postgres -d ecommerce_db
```

### Common SQL Commands

```sql
-- View all products
SELECT name, brand, price FROM products;

-- Count products with embeddings
SELECT COUNT(*) FROM products WHERE embedding IS NOT NULL;

-- View conversations
SELECT * FROM conversations ORDER BY created_at DESC LIMIT 10;

-- Exit
\q
```

## File Locations

Default Docker volumes location:
```
C:\Users\<YourUsername>\AppData\Local\Docker\wsl\data
```

Or use:
```cmd
docker volume ls
docker volume inspect whatsapp-ecommerce-rag_postgres_data
```

## Development in Windows

### Using VS Code

1. Install VS Code: https://code.visualstudio.com
2. Install extensions:
   - Java Extension Pack
   - Spring Boot Extension Pack
   - Docker
3. Open project folder in VS Code
4. Use integrated terminal for commands

### Using IntelliJ IDEA

1. Install IntelliJ IDEA (Community or Ultimate)
2. Open project as Maven project
3. Run `WhatsAppRagApplication.java`

## Building from Source

```cmd
# Build with Maven
mvn clean package

# Run the JAR
java -jar target\whatsapp-rag-assistant-1.0.0.jar
```

## Windows-Specific Tips

### 1. Path Separators
Use backslashes `\` for Windows paths:
```cmd
C:\Users\YourName\whatsapp-ecommerce-rag
```

### 2. Environment Variables
Set temporarily:
```cmd
set GROQ_API_KEY=your-key
set HUGGINGFACE_API_KEY=your-key
```

Set permanently (requires restart):
```cmd
setx GROQ_API_KEY "your-key"
setx HUGGINGFACE_API_KEY "your-key"
```

### 3. Running in Background
```cmd
start /B docker-compose up
```

### 4. Using Windows Subsystem for Linux (WSL)
If you prefer Linux commands:
```cmd
# Install WSL2
wsl --install

# Then use Linux commands
wsl
cd /mnt/c/path/to/project
./start.sh
```

## Firewall Configuration

If you have firewall issues:

1. **Open Windows Defender Firewall**
2. **Click "Allow an app through firewall"**
3. **Add Docker Desktop**
4. **Allow on both Private and Public networks**

## Performance Tips

1. **Increase Docker Resources**
   - Open Docker Desktop
   - Go to Settings → Resources
   - Increase Memory to 4GB+
   - Increase CPU to 2+ cores

2. **Enable WSL 2 Backend**
   - Docker Desktop → Settings → General
   - Check "Use WSL 2 based engine"

3. **Disable Antivirus Scanning** for Docker folders
   - Add exclusion for:
     - `C:\Program Files\Docker`
     - `C:\ProgramData\Docker`

## Updates

### Update Docker Images

```cmd
docker-compose pull
docker-compose up -d
```

### Update Project Code

```cmd
git pull
docker-compose build
docker-compose up -d
```

## Uninstall

### Stop and Remove Everything

```cmd
docker-compose down -v
docker system prune -a
```

### Remove Project Files

```cmd
rmdir /s /q C:\path\to\whatsapp-ecommerce-rag
```

## Getting Help

### Check Service Status

```cmd
docker-compose ps
```

### View Full Logs

```cmd
docker-compose logs --tail=100 spring-app
```

### Access PostgreSQL Logs

```cmd
docker-compose logs postgres
```

### System Information

```cmd
systeminfo
docker info
docker-compose version
```

## Common Windows Commands Reference

| Action | Command Prompt | PowerShell |
|--------|---------------|------------|
| List files | `dir` | `ls` or `dir` |
| Change directory | `cd folder` | `cd folder` |
| Clear screen | `cls` | `Clear-Host` or `cls` |
| Environment vars | `set` | `Get-ChildItem Env:` |
| Run as admin | Right-click → Run as admin | Right-click → Run as admin |
| Stop process | `Ctrl + C` | `Ctrl + C` |

## Scheduling with Task Scheduler

To auto-start on Windows boot:

1. Open Task Scheduler
2. Create Basic Task
3. Trigger: At startup
4. Action: Start a program
5. Program: `docker-compose.exe`
6. Arguments: `up -d`
7. Start in: `C:\path\to\project`

---

## Quick Reference Card

```
┌─────────────────────────────────────────────┐
│         Quick Commands (Windows)            │
├─────────────────────────────────────────────┤
│ Start:     start.bat or .\start.ps1         │
│ Stop:      docker-compose down              │
│ Logs:      docker-compose logs -f           │
│ Restart:   docker-compose restart           │
│ Status:    docker-compose ps                │
│ Clean:     docker-compose down -v           │
│ Database:  docker-compose exec postgres ... │
│ Test:      curl localhost:8080/...          │
└─────────────────────────────────────────────┘
```

---

For more help, see:
- README.md
- TROUBLESHOOTING.md
- TESTING.md

Happy coding on Windows! 🪟🚀
