# Project Setup & Deployment Guide

## Quick Start (5 minutes)

### Step 1: Prerequisites
Ensure you have installed:
- ✅ Java 21 JDK or later: [Download](https://www.oracle.com/java/technologies/downloads/#java21)
- ✅ PostgreSQL 15+: [Download](https://www.postgresql.org/download/)
- ✅ Maven 3.8+: [Download](https://maven.apache.org/download.cgi)

### Step 2: Create PostgreSQL Database
```bash
# Connect to PostgreSQL
psql -U postgres

# Create the database
CREATE DATABASE ordermanagement;

# Exit
\q
```

### Step 3: Set Environment Variables

**Windows (PowerShell):**
```powershell
$env:DB_PASSWORD = "your_postgres_password"
$env:JWT_SECRET_KEY = "dGVzdHNlY3JldGtleWZvcmp3dHRlc3QzMjBiaXRzZXJpYWxpemVkYmFzZTY0"
```

**Linux/macOS:**
```bash
export DB_PASSWORD="your_postgres_password"
export JWT_SECRET_KEY="dGVzdHNlY3JldGtleWZvcmp3dHRlc3QzMjBiaXRzZXJpYWxpemVkYmFzZTY0"
```

### Step 4: Build & Run
```bash
# Build
mvn clean install -DskipTests

# Run
java -jar target/order-management-api-0.0.1-SNAPSHOT.jar
```

Server running at: `http://localhost:8080`

---

## Detailed Configuration

### Environment Variables

| Variable | Required | Default | Description |
|----------|----------|---------|-------------|
| `DB_PASSWORD` | ✅ Yes | - | PostgreSQL password for `postgres` user |
| `DB_USERNAME` | ❌ No | `postgres` | PostgreSQL username |
| `JWT_SECRET_KEY` | ✅ Yes | - | 256-bit Base64-encoded key for JWT signing |
| `JWT_EXPIRATION` | ❌ No | `86400000` | Token expiration in milliseconds (default: 24 hours) |

### Database Schema
Flyway automatically initializes these tables on first run:

**users** - User accounts and authentication
```sql
id (UUID, PK) | email (VARCHAR, UNIQUE) | password (VARCHAR) | role (VARCHAR)
```

**products** - Product inventory
```sql
id (UUID, PK) | name (VARCHAR) | price (DECIMAL) | stock_quantity (INT)
```

**orders** - Customer orders
```sql
id (UUID, PK) | user_id (UUID, FK) | order_date (TIMESTAMP) | total_amount (DECIMAL) | status (VARCHAR)
```

---

## Development

### Build
```bash
mvn clean install
```

### Run with Maven
```bash
mvn spring-boot:run
```

### Run JAR directly
```bash
java -jar target/order-management-api-0.0.1-SNAPSHOT.jar
```

### Run Tests
```bash
mvn test
```

### Skip Tests (faster build)
```bash
mvn clean install -DskipTests
```

---

## API Testing

### Using curl

**1. Register a new user:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "SecurePass123!"
  }'
```

**2. Login to get JWT token:**
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "SecurePass123!"
  }' | grep -o '"token":"[^"]*' | cut -d'"' -f4)

echo "Token: $TOKEN"
```

**3. Create an order (requires authentication):**
```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "productIds": ["product-id-1", "product-id-2"]
  }'
```

### Using Postman

1. Import endpoints from the project documentation
2. Set `{{token}}` variable from login response
3. Use `Authorization: Bearer {{token}}` header for protected endpoints

---

## Troubleshooting

### Port 8080 already in use
```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>
```

### Database connection failed
- Verify PostgreSQL is running: `psql -U postgres`
- Check `DB_PASSWORD` environment variable is set correctly
- Verify database exists: `CREATE DATABASE ordermanagement;`

### JWT Secret Key error
- Ensure `JWT_SECRET_KEY` is a valid Base64-encoded 256-bit string
- For production, generate a secure key: 
  ```bash
  # Generate 32 bytes and encode to Base64
  openssl rand -base64 32
  ```

### Flyway migration errors
- Check database permissions for `postgres` user
- Review migration scripts in `src/main/resources/db/migration/`
- Verify database schema doesn't conflict with migrations

---

## Production Deployment

### Security Checklist
- [ ] Generate a new JWT secret key for production
- [ ] Use strong, unique PostgreSQL password
- [ ] Enable HTTPS/TLS for all endpoints
- [ ] Configure CORS for specific origins only
- [ ] Rotate JWT tokens regularly
- [ ] Implement rate limiting
- [ ] Set up comprehensive logging
- [ ] Enable database backups

### Environment Variables (Production)
```bash
# Set strong credentials
export DB_PASSWORD="<strong-random-password>"
export JWT_SECRET_KEY="<new-base64-256bit-key>"

# Optional: Configure for production
export SPRING_PROFILES_ACTIVE="prod"
```

### Docker Deployment
```bash
# Build Docker image
docker build -t order-api:1.0 .

# Run with environment variables
docker run -e DB_PASSWORD=$DB_PASSWORD \
           -e JWT_SECRET_KEY=$JWT_SECRET_KEY \
           -p 8080:8080 \
           order-api:1.0
```

---

## Architecture Overview

```
┌─────────────────────────────────────────────────────┐
│           REST API (Spring Boot 3)                  │
│  POST /api/v1/auth/register                         │
│  POST /api/v1/auth/login                            │
│  POST /api/v1/orders                                │
│  GET  /api/v1/orders/{orderId}                      │
└──────────────────┬──────────────────────────────────┘
                   │
         ┌─────────▼──────────┐
         │ Spring Security    │
         │ + JWT Filter       │
         │ (Stateless Auth)   │
         └─────────┬──────────┘
                   │
       ┌───────────┴────────────┐
       │                        │
   ┌───▼────────────┐  ┌───────▼──────────┐
   │ Service Layer  │  │ Security Config  │
   │ - AuthService  │  │ - JWT Validation │
   │ - OrderService │  │ - CORS Config    │
   │ - JwtService   │  │ - Password Enc   │
   └───┬────────────┘  └──────────────────┘
       │
   ┌───▼────────────┐
   │  Repository    │
   │  (JPA/Spring   │
   │   Data)        │
   └───┬────────────┘
       │
   ┌───▼──────────────────┐
   │ PostgreSQL Database  │
   │ - users              │
   │ - products           │
   │ - orders             │
   │ (Flyway Migrations)  │
   └──────────────────────┘
```

---

## Key Features

✅ **Stateless JWT Authentication** - No session state, fully RESTful  
✅ **Transactional Safety** - ACID-compliant operations with rollback support  
✅ **Role-Based Access Control** - USER and ADMIN roles  
✅ **Database Migrations** - Flyway version-controlled schema evolution  
✅ **Security Best Practices** - BCrypt passwords, CORS, CSRF protection  
✅ **Clean Architecture** - Separation of concerns, dependency injection  
✅ **Production Ready** - Error handling, logging, input validation  

---

## Support & Contact

For issues or questions:
1. Check logs: Application logs show detailed error messages
2. Review code comments in `src/main/java/`
3. Check this guide's troubleshooting section
4. Review Spring Boot documentation: https://spring.io/projects/spring-boot

---

**Last Updated:** 2026-08-31  
**Java Version:** 21 LTS  
**Spring Boot Version:** 3.3.4  
**PostgreSQL Version:** 15+
