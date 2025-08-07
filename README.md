# Database and Redis Integration Testing

This document provides instructions for testing the PostgreSQL and Redis integration in the Spring Boot application.

## Starting the Application

1. Start the services using Docker Compose:
```bash
docker-compose up -d
```

2. The application will be available at `http://localhost:8080`

## Testing Endpoints

### Health Check
Check if both database and Redis are working:
```bash
curl http://localhost:8080/api/health
```

### Redis Testing

Test Redis connection:
```bash
curl http://localhost:8080/api/redis/test
```

Set a value in Redis:
```bash
curl -X POST http://localhost:8080/api/redis/set \
  -H "Content-Type: application/json" \
  -d '{"key": "test-key", "value": "test-value"}'
```

Get a value from Redis:
```bash
curl http://localhost:8080/api/redis/get/test-key
```

### Database Testing

Create a user (stored in PostgreSQL):
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john_doe",
    "email": "john@example.com",
    "fullName": "John Doe"
  }'
```

Get all users:
```bash
curl http://localhost:8080/api/users
```

Get a specific user by ID (will use Redis cache on second request):
```bash
curl http://localhost:8080/api/users/1
```

Get a user by username (will use Redis cache on second request):
```bash
curl http://localhost:8080/api/users/search/john_doe
```

Get active users only:
```bash
curl http://localhost:8080/api/users/active
```

Delete a user:
```bash
curl -X DELETE http://localhost:8080/api/users/1
```

## What This Demonstrates

1. **PostgreSQL Integration**: Users are stored in a PostgreSQL database using JPA/Hibernate
2. **Redis Caching**: User data is automatically cached in Redis for faster retrieval
3. **Cache-aside Pattern**: The application checks Redis first, then falls back to the database
4. **Cache Invalidation**: When users are updated or deleted, the cache is updated accordingly
5. **Connection Testing**: Health check endpoints verify both database and Redis connectivity

## Key Features

- **Automatic table creation**: Hibernate creates the `users` table automatically
- **Caching strategy**: Frequently accessed data is cached with TTL
- **Error handling**: Graceful fallback when cache is unavailable
- **Logging**: Detailed logs show cache hits/misses and database queries
- **Health monitoring**: Real-time status of both storage systems

## Docker Services

- **PostgreSQL**: Available on port 5432 (internal)
- **Redis**: Available on port 6379 (internal)
- **Spring Boot App**: Available on port 8080

The application automatically connects to the containerized services using the hostnames defined in docker-compose.yaml.
# springboot-demo
