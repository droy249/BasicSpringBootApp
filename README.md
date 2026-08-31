# High-Performance Order & Inventory Management API

A production-ready, highly scalable backend microservice built using **Java 21** and **Spring Boot 3**. This project demonstrates modern enterprise backend design patterns, robust relational database migrations, relational data integrity, and strict stateless security practices.

---

## 🛠️ Architecture & Tech Stack

- **Backend Framework:** Java 21 (LTS) & Spring Boot 3.3.4
- **Database Engine:** PostgreSQL 15+ (Relational Database)
- **Database Migration:** Flyway (Version-controlled schema evolution)
- **Security Layer:** Spring Security 6+ & Stateless JWT (JSON Web Tokens)
- **Code Optimization:** Project Lombok (Boilerplate reduction)
- **Testing Suite:** JUnit 5, Mockito, & MockMvc (Integration & Unit testing)
- **Build Tool:** Maven

---

## 🚀 Key Engineering Features

### 1. Enterprise Security with Stateless JWT
- Implemented a custom `JwtAuthenticationFilter` that intercepts incoming HTTP requests.
- Validates bearer tokens using the `io.jsonwebtoken` library and dynamically populates the Spring `SecurityContextHolder`.
- All endpoints are locked down by default, except for designated authentication pathways (`/api/v1/auth/**`).

### 2. Transactional Database Safety & Schema Evolution
- Engineered strict relational schemas with foreign key constraints mapping `Users`, `Products`, and `Orders`.
- Utilizes **Flyway Migration Scripts** (`V1__init_schema.sql`, `V2__create_orders_schema.sql`) to guarantee repeatable database initialization across environments.
- Core ordering logic is wrapped inside Spring's `@Transactional` boundaries. If a product goes out of stock mid-checkout, the entire operation safely rolls back to preserve inventory metrics.

### 3. Comprehensive Automated Testing
- Built a testing suite using **JUnit 5** and **MockMvc** to simulate real-world API requests in an isolated environment.
- Configured an in-memory **H2 Database** profile specifically for the testing lifecycle, keeping production storage clean.

---

## API Usage Examples

These examples reflect the current implementation in this codebase and are validated against the actual Spring Boot API contract.

### 1. Register a new user

```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "SecurePass123!"
  }'
```

Example response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "demo@example.com",
  "role": "USER"
}
```

### 2. Log in to receive a JWT

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "demo@example.com",
    "password": "SecurePass123!"
  }'
```

Example response:

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "demo@example.com",
  "role": "USER"
}
```

Save the token for protected requests:

```bash
export TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

### 3. Create an order

This app expects a list of product UUIDs in the request body:

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "productIds": [
      "550e8400-e29b-41d4-a716-446655440000",
      "550e8400-e29b-41d4-a716-446655440001"
    ]
  }'
```

Example response:

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440002",
  "userId": "550e8400-e29b-41d4-a716-446655440003",
  "orderDate": "2026-08-31T14:30:00",
  "totalAmount": 99.98,
  "status": "CONFIRMED"
}
```

### 4. Fetch a single order

```bash
curl -X GET http://localhost:8080/api/v1/orders/550e8400-e29b-41d4-a716-446655440002 \
  -H "Authorization: Bearer $TOKEN"
```

Example response:

```json
{
  "id": "550e8400-e29b-41d4-a716-446655440002",
  "userId": "550e8400-e29b-41d4-a716-446655440003",
  "orderDate": "2026-08-31T14:30:00",
  "totalAmount": 99.98,
  "status": "CONFIRMED"
}
```

### 5. Insufficient stock rollback example

The order flow is wrapped in a transactional boundary. If a product is missing or stock is too low, the request fails and the transaction rolls back instead of leaving partial state behind.

```bash
curl -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "productIds": [
      "550e8400-e29b-41d4-a716-446655440999"
    ]
  }'
```

Example failure response:

```json
{
  "timestamp": "2026-08-31T14:30:00",
  "status": 400,
  "message": "One or more products were not found"
}
```

> Note: this project does not currently expose `/api/v1/products` endpoints. The implemented public API is auth + order management, and the order payload is based on `productIds`, not `productId` + `quantity`.

---

## 📂 Project Structure

```text
src/main/java/com/globalcareer/ordermanagement/
│
├── config/          # Spring Security 6+, JWT Filter, & Encryption Beans
├── controller/      # REST API Endpoints (Auth, Orders, Products)
├── entity/          # JPA Relational Entities (User, Order, Product)
├── repository/      # Spring Data JPA Interfaces for Postgres Queries
└── service/         # Transactional Business Logic & JWT Utilities
```

---

## 🏁 Getting Started Locally

### Prerequisites
- **Java 21 JDK** installed
- **PostgreSQL 15+** server running locally on port `5432`
- **Maven 3.8+** installed

### 1. Database Setup
Log into your local PostgreSQL instance and create the database:
```sql
CREATE DATABASE ordermanagement;
```

### 2. Set Environment Variables
Before running the application, set these **required** environment variables:

**Windows (PowerShell):**
```powershell
$env:DB_PASSWORD="your_postgres_password"
$env:JWT_SECRET_KEY="dGVzdHNlY3JldGtleWZvcmp3dHRlc3QzMjBiaXRzZXJpYWxpemVkYmFzZTY0"
$env:DB_USERNAME="postgres"  # optional, defaults to 'postgres'
```

**Windows (CMD):**
```cmd
set DB_PASSWORD=your_postgres_password
set JWT_SECRET_KEY=dGVzdHNlY3JldGtleWZvcmp3dHRlc3QzMjBiaXRzZXJpYWxpemVkYmFzZTY0
set DB_USERNAME=postgres
```

**Linux/Mac:**
```bash
export DB_PASSWORD="your_postgres_password"
export JWT_SECRET_KEY="dGVzdHNlY3JldGtleWZvcmp3dHRlc3QzMjBiaXRzZXJpYWxpemVkYmFzZTY0"
export DB_USERNAME="postgres"
```

### 3. Build and Run
Build the project:
```bash
mvn clean install -DskipTests
```

Run the application server:
```bash
java -jar target/order-management-api-0.0.1-SNAPSHOT.jar
```

Or use Maven directly:
```bash
mvn spring-boot:run
```

The server will initialize and begin listening on **`http://localhost:8080`**. Flyway will automatically run SQL migration files to set up the database schema.

---

## 📡 API Endpoints

### Authentication

**Register User**
```bash
POST /api/v1/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123!"
}

Response (201 Created):
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "user@example.com",
  "role": "USER"
}
```

**Login User**
```bash
POST /api/v1/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "SecurePassword123!"
}

Response (200 OK):
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "user@example.com",
  "role": "USER"
}
```

### Orders (Requires Authentication)

**Create Order**
```bash
POST /api/v1/orders
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json

{
  "productIds": ["550e8400-e29b-41d4-a716-446655440000", "550e8400-e29b-41d4-a716-446655440001"]
}

Response (201 Created):
{
  "id": "550e8400-e29b-41d4-a716-446655440002",
  "userId": "550e8400-e29b-41d4-a716-446655440003",
  "orderDate": "2026-08-31T14:30:00",
  "totalAmount": 99.98,
  "status": "CONFIRMED"
}
```

**Get Order**
```bash
GET /api/v1/orders/{orderId}
Authorization: Bearer <JWT_TOKEN>

Response (200 OK):
{
  "id": "550e8400-e29b-41d4-a716-446655440002",
  "userId": "550e8400-e29b-41d4-a716-446655440003",
  "orderDate": "2026-08-31T14:30:00",
  "totalAmount": 99.98,
  "status": "CONFIRMED"
}
```

---

## 🧪 Running Tests

Run the integration test suite:
```bash
mvn test
```

**Note:** Tests use an in-memory H2 database and Flyway is disabled during tests to ensure fast execution and isolation.

---

## 🔒 Security Features

- **Stateless JWT Authentication:** No session state stored on server
- **Role-Based Authorization:** USER and ADMIN roles supported
- **CORS Configuration:** Restricted to specified origins for production security
- **Password Encryption:** BCrypt hashing with salt
- **Transactional Safety:** Database operations rolled back on business logic failures
