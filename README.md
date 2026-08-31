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
- **PostgreSQL** server running locally on port `5432`
- **Maven** installed

### 1. Database Setup
Log into your local PostgreSQL instance and create the database instance:
```sql
CREATE DATABASE ordermanagement;
```

### 2. Configure Environment Properties
Open `src/main/resources/application.yml` and update the database password field to match your local PostgreSQL server setup:
```yaml
spring:
  datasource:
    password: YOUR_POSTGRES_PASSWORD
```

### 3. Compile and Run
Run the following standard Maven command in your terminal to build the artifact and launch the application server:
```bash
mvn clean spring-boot:run
```
The server will initialize and begin listening on **`http://localhost:8080`**. Flyway will automatically run your SQL migration files to stand up the schema structure.

---

## 🧪 Running Automated Tests

To validate the endpoints, security configuration, and service mock layers, trigger the integration test pipeline using:
```bash
mvn test
```
