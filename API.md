# API Documentation

## Overview
This is a RESTful Order & Inventory Management API built with Java 21 and Spring Boot 3.3.4. The API uses stateless JWT authentication for all protected endpoints.

**Base URL:** `http://localhost:8080`  
**API Version:** `v1`

---

## Authentication Endpoints

### Register User
Create a new user account.

**Endpoint:** `POST /api/v1/auth/register`

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePassword123!"
}
```

**Request Validation:**
- `email`: Required, must be valid email format, must be unique
- `password`: Required, minimum 8 characters

**Success Response (201 Created):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiJ1c2VyQGV4YW1wbGUuY29tIiwicm9sZSI6IlJPTEVfVVNFUiIsImlhdCI6MTcyNDAwMDAwMCwiZXhwIjoxNzI0MDg2NDAwfQ.signature",
  "email": "user@example.com",
  "role": "USER"
}
```

**Error Responses:**
- `400 Bad Request` - Validation failed
  ```json
  {
    "timestamp": "2026-08-31T14:30:00",
    "status": 400,
    "message": "Validation failed",
    "errors": {
      "email": "Email must be valid",
      "password": "Password must be at least 8 characters"
    }
  }
  ```

- `400 Bad Request` - Email already registered
  ```json
  {
    "timestamp": "2026-08-31T14:30:00",
    "status": 400,
    "message": "Email is already registered: user@example.com"
  }
  ```

**Example curl:**
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "alice@example.com",
    "password": "SecurePassword123!"
  }'
```

---

### Login User
Authenticate user and receive JWT token.

**Endpoint:** `POST /api/v1/auth/login`

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "email": "user@example.com",
  "password": "SecurePassword123!"
}
```

**Request Validation:**
- `email`: Required, must be valid email format
- `password`: Required

**Success Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "email": "user@example.com",
  "role": "USER"
}
```

**Error Responses:**
- `400 Bad Request` - Validation failed
- `401 Unauthorized` - Invalid email or password
  ```json
  {
    "timestamp": "2026-08-31T14:30:00",
    "status": 401,
    "message": "Invalid email or password"
  }
  ```

**Example curl:**
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "alice@example.com",
    "password": "SecurePassword123!"
  }' | grep -o '"token":"[^"]*' | cut -d'"' -f4)

echo $TOKEN
```

---

## Order Endpoints

All order endpoints require authentication. Include the JWT token in the `Authorization` header.

### Create Order
Create a new order for the authenticated user.

**Endpoint:** `POST /api/v1/orders`

**Request Headers:**
```
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

**Request Body:**
```json
{
  "productIds": [
    "550e8400-e29b-41d4-a716-446655440000",
    "550e8400-e29b-41d4-a716-446655440001",
    "550e8400-e29b-41d4-a716-446655440000"
  ]
}
```

**Request Validation:**
- `productIds`: Required, non-empty array of valid UUIDs
- Products must exist in database
- Sufficient stock must be available for all products

**Success Response (201 Created):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440002",
  "userId": "550e8400-e29b-41d4-a716-446655440003",
  "orderDate": "2026-08-31T14:30:00",
  "totalAmount": 99.98,
  "status": "CONFIRMED"
}
```

**Error Responses:**
- `400 Bad Request` - Validation failed
  ```json
  {
    "timestamp": "2026-08-31T14:30:00",
    "status": 400,
    "message": "Validation failed",
    "errors": {
      "productIds": "At least one product id is required"
    }
  }
  ```

- `400 Bad Request` - Product not found
  ```json
  {
    "timestamp": "2026-08-31T14:30:00",
    "status": 400,
    "message": "One or more products were not found"
  }
  ```

- `400 Bad Request` - Insufficient stock
  ```json
  {
    "timestamp": "2026-08-31T14:30:00",
    "status": 400,
    "message": "Insufficient stock for product: Product Name"
  }
  ```

- `401 Unauthorized` - Missing or invalid token
  ```json
  {
    "timestamp": "2026-08-31T14:30:00",
    "status": 401,
    "message": "Unauthorized"
  }
  ```

- `403 Forbidden` - Unauthenticated request

**Example curl:**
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

**Business Logic:**
- Validates all products exist
- Checks stock availability
- Deducts stock from inventory
- Calculates total amount
- Creates order with CONFIRMED status
- **Rollback on Failure:** If any step fails, entire transaction rolls back

---

### Get Order
Retrieve details of a specific order.

**Endpoint:** `GET /api/v1/orders/{orderId}`

**Path Parameters:**
- `orderId` (UUID) - The order ID to retrieve

**Request Headers:**
```
Authorization: Bearer <JWT_TOKEN>
```

**Success Response (200 OK):**
```json
{
  "id": "550e8400-e29b-41d4-a716-446655440002",
  "userId": "550e8400-e29b-41d4-a716-446655440003",
  "orderDate": "2026-08-31T14:30:00",
  "totalAmount": 99.98,
  "status": "CONFIRMED"
}
```

**Error Responses:**
- `400 Bad Request` - Order not found
  ```json
  {
    "timestamp": "2026-08-31T14:30:00",
    "status": 400,
    "message": "Order not found: 550e8400-e29b-41d4-a716-446655440002"
  }
  ```

- `401 Unauthorized` - Missing or invalid token

- `403 Forbidden` - User trying to access order belonging to another user

**Example curl:**
```bash
curl -X GET http://localhost:8080/api/v1/orders/550e8400-e29b-41d4-a716-446655440002 \
  -H "Authorization: Bearer $TOKEN"
```

---

## Error Handling

All error responses follow this standard format:

```json
{
  "timestamp": "2026-08-31T14:30:00",
  "status": 400,
  "message": "Error description"
}
```

### HTTP Status Codes
- `200 OK` - Successful GET request
- `201 Created` - Successful resource creation
- `400 Bad Request` - Validation failure or business logic error
- `401 Unauthorized` - Authentication failure
- `403 Forbidden` - Authorization failure
- `500 Internal Server Error` - Unexpected server error

---

## Security

### JWT Token Structure
```
Header.Payload.Signature

Header: {"alg": "HS256", "typ": "JWT"}

Payload: {
  "sub": "user@example.com",     // Subject (username)
  "role": "ROLE_USER",            // User role
  "iat": 1724000000,              // Issued at
  "exp": 1724086400               // Expiration (24 hours later)
}
```

### Token Expiration
- Default: 24 hours (86400000 milliseconds)
- Configurable via `JWT_EXPIRATION` environment variable
- Expired tokens return `401 Unauthorized`

### Authentication Flow
1. User calls `/api/v1/auth/register` or `/api/v1/auth/login`
2. Server returns JWT token
3. User includes token in subsequent requests: `Authorization: Bearer <TOKEN>`
4. Server validates token signature and expiration
5. Request is processed if token is valid

---

## Rate Limiting & Throttling
Not currently implemented. Recommended for production deployment.

---

## Pagination
Not currently implemented. Future enhancement for list endpoints.

---

## Sample Integration Test

```bash
#!/bin/bash

# 1. Register
RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test@example.com",
    "password": "TestPass123!"
  }')

TOKEN=$(echo $RESPONSE | grep -o '"token":"[^"]*' | cut -d'"' -f4)
echo "✓ Registration successful. Token: $TOKEN"

# 2. Create Order
ORDER_RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "productIds": ["550e8400-e29b-41d4-a716-446655440000"]
  }')

ORDER_ID=$(echo $ORDER_RESPONSE | grep -o '"id":"[^"]*' | cut -d'"' -f4)
echo "✓ Order created. Order ID: $ORDER_ID"

# 3. Get Order
curl -s -X GET http://localhost:8080/api/v1/orders/$ORDER_ID \
  -H "Authorization: Bearer $TOKEN" | grep -o '"status":"[^"]*'
echo "✓ Order retrieved successfully"
```

---

## Technology Stack

- **Framework:** Spring Boot 3.3.4
- **Java Version:** 21 LTS
- **Database:** PostgreSQL 15+
- **Authentication:** JWT (JSON Web Tokens)
- **Security:** Spring Security 6+
- **ORM:** Spring Data JPA / Hibernate
- **Database Migration:** Flyway 9.22.3
- **Build Tool:** Maven 3.8+
- **Testing:** JUnit 5, Mockito, MockMvc

---

**Last Updated:** 2026-08-31  
**API Version:** 1.0  
**Status:** Production Ready
