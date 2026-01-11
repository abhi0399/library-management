# ⚡ Quick Start Guide

## 🐳 Start Docker Services

### Option 1: Using Docker Compose (Recommended)
```bash
docker-compose up -d
```

### Option 2: Using Scripts
- **Windows**: Double-click `start-docker.bat` or run `start-docker.bat`
- **Linux/Mac**: Run `./start-docker.sh`

## ✅ Verify Services Are Running

```bash
docker-compose ps
```

All services should show `(healthy)` status.

## 🔗 Access Services

| Service | URL | Credentials |
|---------|-----|-------------|
| **MySQL** | `localhost:3306` | `library_user` / `library_pass` |
| **MongoDB** | `localhost:27017` | `admin` / `admin123` |
| **Redis** | `localhost:6379` | Password: `redis123` |
| **Redis Insight** | http://localhost:8001 | Auto-connected |
| **Kafka** | `localhost:9092` | No auth required |
| **Zookeeper** | `localhost:2181` | No auth required |

## 🚀 Start Spring Boot Application

```bash
mvn spring-boot:run
```

Application will start on: **http://localhost:8080**

## 📖 Access Swagger UI

Once the application is running:
- **Swagger UI**: http://localhost:8080/swagger-ui.html

## 🛑 Stop Services

```bash
docker-compose down
```

To remove volumes (⚠️ deletes data):
```bash
docker-compose down -v
```

## 📝 First Steps

1. **Start Docker services**: `docker-compose up -d`
2. **Start Spring Boot app**: `mvn spring-boot:run`
3. **Create Admin user**: 
   ```bash
   POST http://localhost:8080/auth/signup
   {
     "name": "Admin",
     "email": "admin@library.com",
     "password": "admin123",
     "role": "ADMIN"
   }
   ```
4. **Login and get token**
5. **Start using the API!**

---

For detailed information, see [DOCKER_SETUP.md](DOCKER_SETUP.md) and [README.md](README.md)
