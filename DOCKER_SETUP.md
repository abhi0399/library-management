# 🐳 Docker Setup Guide

This guide explains how to set up and run all required services using Docker Compose.

## 📋 Prerequisites

- Docker installed (version 20.10 or higher)
- Docker Compose installed (version 2.0 or higher)
- At least 4GB of free disk space for volumes

## 🚀 Quick Start

### 1. Start All Services

```bash
docker-compose up -d
```

This will start all services in detached mode:
- MySQL (port 3306)
- MongoDB (port 27017)
- Redis (port 6379)
- Redis Insight (port 8001)
- Zookeeper (port 2181)
- Kafka (port 9092)

### 2. Check Service Status

```bash
docker-compose ps
```

### 3. View Logs

```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f mysql
docker-compose logs -f redis
docker-compose logs -f kafka
```

### 4. Stop All Services

```bash
docker-compose down
```

### 5. Stop and Remove Volumes (⚠️ Deletes Data)

```bash
docker-compose down -v
```

## 📦 Services Overview

### MySQL
- **Port**: 3306
- **Database**: `library_management`
- **Root Password**: `root`
- **User**: `library_user`
- **Password**: `library_pass`
- **Volume**: `./volumes/mysql`

### MongoDB
- **Port**: 27017
- **Database**: `library_audit`
- **Username**: `admin`
- **Password**: `admin123`
- **Volume**: `./volumes/mongodb`

### Redis
- **Port**: 6379
- **Password**: `redis123`
- **Volume**: `./volumes/redis`
- **Persistence**: AOF (Append Only File) enabled

### Redis Insight
- **Port**: 8001
- **URL**: http://localhost:8001
- **Volume**: `./volumes/redis-insight`
- **Auto-connected** to Redis instance

### Zookeeper
- **Port**: 2181
- **Volume**: `./volumes/zookeeper`
- **Required for**: Kafka

### Kafka
- **Port**: 9092 (external), 9093 (internal)
- **Volume**: `./volumes/kafka`
- **Topics**: Auto-created on first use

## 🔧 Configuration

### Update Application Properties

After starting Docker services, update `application.properties`:

```properties
# MySQL (using Docker service)
spring.datasource.url=jdbc:mysql://localhost:3306/library_management?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=library_user
spring.datasource.password=library_pass

# MongoDB (using Docker service)
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.database=library_audit
spring.data.mongodb.username=admin
spring.data.mongodb.password=admin123

# Redis (using Docker service)
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.data.redis.password=redis123

# Kafka (using Docker service)
spring.kafka.bootstrap-servers=localhost:9092
```

### Custom Passwords

To use custom passwords, create `docker-compose.override.yml`:

```yaml
version: '3.8'

services:
  mysql:
    environment:
      MYSQL_ROOT_PASSWORD: your_password
      MYSQL_PASSWORD: your_password

  mongodb:
    environment:
      MONGO_INITDB_ROOT_PASSWORD: your_password

  redis:
    command: redis-server --appendonly yes --requirepass your_password
```

## 🔍 Accessing Services

### Redis Insight (Web UI)

1. Open browser: http://localhost:8001
2. Click "Add Redis Database"
3. Use these settings:
   - **Host**: `redis`
   - **Port**: `6379`
   - **Password**: `redis123`
   - **Database Alias**: `Library Redis`

### MySQL Command Line

```bash
docker exec -it library-mysql mysql -u root -proot
```

### MongoDB Shell

```bash
docker exec -it library-mongodb mongosh -u admin -p admin123
```

### Redis CLI

```bash
docker exec -it library-redis redis-cli -a redis123
```

### Kafka Topics

```bash
# List topics
docker exec -it library-kafka kafka-topics --bootstrap-server localhost:9092 --list

# Create topic
docker exec -it library-kafka kafka-topics --bootstrap-server localhost:9092 --create --topic audit_logs --partitions 1 --replication-factor 1

# Describe topic
docker exec -it library-kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic audit_logs
```

## 📊 Health Checks

All services include health checks. Check service health:

```bash
docker-compose ps
```

Look for `(healthy)` status next to service names.

## 🗂️ Volume Structure

```
volumes/
├── mysql/              # MySQL data files
├── mongodb/            # MongoDB data files
├── mongodb-config/     # MongoDB config files
├── redis/              # Redis data files
├── redis-insight/      # Redis Insight data
├── zookeeper/          # Zookeeper data
├── zookeeper-logs/     # Zookeeper logs
└── kafka/              # Kafka data files
```

## 🔄 Common Operations

### Restart a Specific Service

```bash
docker-compose restart mysql
docker-compose restart redis
```

### View Service Logs

```bash
# Follow logs
docker-compose logs -f mysql

# Last 100 lines
docker-compose logs --tail=100 mysql
```

### Execute Commands in Container

```bash
# MySQL
docker exec -it library-mysql bash

# Redis
docker exec -it library-redis redis-cli -a redis123

# Kafka
docker exec -it library-kafka bash
```

### Backup Volumes

```bash
# Backup MySQL
docker exec library-mysql mysqldump -u root -proot library_management > backup.sql

# Backup MongoDB
docker exec library-mongodb mongodump --archive=/backup.archive --username=admin --password=admin123

# Backup Redis
docker exec library-redis redis-cli -a redis123 SAVE
```

## 🐛 Troubleshooting

### Port Already in Use

If a port is already in use, either:
1. Stop the conflicting service
2. Change the port in `docker-compose.yml`

### Services Not Starting

```bash
# Check logs
docker-compose logs

# Restart services
docker-compose down
docker-compose up -d
```

### Volume Permission Issues (Linux/Mac)

```bash
# Fix permissions
sudo chown -R $USER:$USER volumes/
```

### Reset Everything

```bash
# Stop and remove everything including volumes
docker-compose down -v

# Remove images (optional)
docker-compose down --rmi all

# Start fresh
docker-compose up -d
```

## 📝 Environment Variables

Key environment variables you can override:

| Service | Variable | Default |
|---------|----------|---------|
| MySQL | `MYSQL_ROOT_PASSWORD` | `root` |
| MySQL | `MYSQL_DATABASE` | `library_management` |
| MySQL | `MYSQL_USER` | `library_user` |
| MySQL | `MYSQL_PASSWORD` | `library_pass` |
| MongoDB | `MONGO_INITDB_ROOT_USERNAME` | `admin` |
| MongoDB | `MONGO_INITDB_ROOT_PASSWORD` | `admin123` |
| Redis | Password in command | `redis123` |

## 🔐 Security Notes

⚠️ **Important**: The default passwords in this setup are for development only!

For production:
1. Use strong, unique passwords
2. Use Docker secrets or environment files
3. Restrict network access
4. Enable SSL/TLS for databases
5. Use Docker networks to isolate services

## 📚 Additional Resources

- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [MySQL Docker Image](https://hub.docker.com/_/mysql)
- [MongoDB Docker Image](https://hub.docker.com/_/mongo)
- [Redis Docker Image](https://hub.docker.com/_/redis)
- [Kafka Docker Image](https://hub.docker.com/r/confluentinc/cp-kafka)

---

**Happy Dockerizing! 🐳**
