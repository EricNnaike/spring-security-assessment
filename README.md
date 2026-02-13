# Spring Security Assessment - JWT Authentication & Authorization System

A production-ready, reusable Spring Boot security starter library with JWT-based authentication and role-based authorization.

## 📋 Overview

This project demonstrates:
- **Reusable Security Starter**: A Spring Boot starter library for JWT authentication
- **Auto-Configuration**: Zero-config setup for consuming applications
- **Clean Architecture**: Proper separation of concerns and modular design
- **Security Best Practices**: BCrypt hashing, stateless JWT, role-based access control

## 🏗️ Project Structure
```
spring-security-assessment/
├── core-security-starter/          # Reusable security library
│   ├── src/main/java/
│   │   └── com/assessment/security/
│   │       ├── config/             # Auto-configuration
│   │       ├── filter/             # JWT & logging filters
│   │       ├── service/            # JWT token service
│   │       ├── model/              # Security models
│   │       ├── exception/          # Error handling
│   │       └── properties/         # Configuration
│   └── pom.xml
│
├── sample-application/             # Demo application
│   ├── src/main/java/
│   │   └── com/assessment/demo/
│   │       ├── controller/         # REST endpoints
│   │       ├── service/            # Business logic
│   │       ├── repository/         # Data access
│   │       ├── entity/             # JPA entities
│   │       └── dto/                # Request/Response objects
│   └── pom.xml
│
└── pom.xml                         # Root configuration
```

## ✨ Features

### Core Security Starter
- ✅ JWT token generation and validation
- ✅ BCrypt password hashing
- ✅ Role-based authorization (@PreAuthorize)
- ✅ Global exception handling (401, 403)
- ✅ Request logging with user context
- ✅ Externalized configuration
- ✅ Spring Boot auto-configuration

### Sample Application
- ✅ Three endpoints demonstrating different access levels
- ✅ H2 in-memory database
- ✅ Demo users (user/admin)
- ✅ Integration tests with RestAssured

## 🚀 Quick Start

### Prerequisites
- Java 17 or higher
- Maven 3.8+ (wrapper included)

### Build & Run
```bash
# 1. Navigate to project
cd spring-security-assessment

# 2. Build everything
./mvnw clean install

# 3. Run the application
./mvnw spring-boot:run -pl sample-application

# 4. Test it's working
curl http://localhost:8080/api/public/health
```

Application runs on: `http://localhost:8080`

## 📡 API Endpoints

### 1. Public Health Check
**No authentication required**
```bash
GET /api/public/health
```

**Response:**
```json
{
  "status": "UP",
  "message": "Application is running"
}
```

### 2. Login
**Get JWT token**
```bash
POST /api/auth/login
Content-Type: application/json

{
  "username": "user",
  "password": "password"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwidXNlcklkIjoxLCJyb2xlcyI6WyJST0xFX1VTRVIiXSwiaWF0IjoxNzA3ODM2NDAwLCJleHAiOjE3MDc5MjI4MDB9.abc123...",
  "type": "Bearer",
  "userId": 1,
  "username": "user",
  "roles": ["ROLE_USER"]
}
```

### 3. Get Current User Profile
**Requires: Authentication**
```bash
GET /api/user/me
Authorization: Bearer {token}
```

**Response:**
```json
{
  "id": 1,
  "username": "user",
  "roles": ["ROLE_USER"],
  "enabled": true
}
```

### 4. Get All Users (Admin Only)
**Requires: ROLE_ADMIN**
```bash
GET /api/admin/users
Authorization: Bearer {admin-token}
```

**Response:**
```json
[
  {
    "id": 1,
    "username": "user",
    "roles": ["ROLE_USER"],
    "enabled": true
  },
  {
    "id": 2,
    "username": "admin",
    "roles": ["ROLE_USER", "ROLE_ADMIN"],
    "enabled": true
  }
]
```

## 🔒 Security Features

### JWT Token Structure
```json
{
  "sub": "username",
  "userId": 1,
  "roles": ["ROLE_USER", "ROLE_ADMIN"],
  "iat": 1707836400,
  "exp": 1707922800
}
```

### Error Responses

**401 Unauthorized**
```json
{
  "timestamp": "2024-02-13T10:30:00",
  "status": 401,
  "error": "Unauthorized",
  "message": "Authentication required. Please provide valid credentials.",
  "path": "/api/user/me"
}
```

**403 Forbidden**
```json
{
  "timestamp": "2024-02-13T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "You do not have permission to access this resource.",
  "path": "/api/admin/users"
}
```

## 🧪 Testing

### Run All Tests
```bash
./mvnw test
```

### Integration Test Coverage
- ✅ Public endpoint access
- ✅ Successful/failed authentication
- ✅ Protected endpoints without auth (401)
- ✅ User endpoints with valid token
- ✅ Admin endpoints with user role (403)
- ✅ Admin endpoints with admin role
- ✅ Invalid token handling

## ⚙️ Configuration

**application.yml**
```yaml
app:
  security:
    jwt-secret: ${JWT_SECRET:MySecretKey...}
    jwt-expiration-ms: 86400000  # 24 hours
    public-endpoints:
      - /api/public/**
      - /api/auth/**
    enable-request-logging: true
```

## 🎓 Using the Starter in Your Project

### 1. Add Dependency
```xml
<dependency>
    <groupId>com.assessment</groupId>
    <artifactId>core-security-starter</artifactId>
    <version>1.0.0</version>
</dependency>
```

### 2. Implement UserDetailsService
```java
@Service
public class MyUserDetailsService implements UserDetailsService {
    @Override
    public UserDetails loadUserByUsername(String username) {
        // Load from your database
        return UserPrincipal.builder()
            .userId(user.getId())
            .username(user.getUsername())
            .password(user.getPassword())
            .roles(user.getRoles())
            .build();
    }
}
```

### 3. Configure
```yaml
app:
  security:
    jwt-secret: ${JWT_SECRET}
    jwt-expiration-ms: 3600000
```

### 4. Use Authorization
```java
@GetMapping("/admin/data")
@PreAuthorize("hasRole('ROLE_ADMIN')")
public ResponseEntity<Data> getAdminData() {
    // Your code
}
```

## 📦 Maven Commands
```bash
# Build everything
./mvnw clean install

# Run application
./mvnw spring-boot:run -pl sample-application

# Run tests
./mvnw test

# Build without tests
./mvnw clean install -DskipTests

# Build specific module
./mvnw clean install -pl core-security-starter

# Package as JAR
./mvnw clean package
```

## 🔐 Production Recommendations

1. **Environment Variables**: Use `${JWT_SECRET}` from environment

## 👨‍💻 Technology Stack

- Spring Boot 3.2.0
- Spring Security 6.2.0
- JJWT 0.12.3
- H2 Database
- Maven 3.9.6
- Java 21
- Lombok
- RestAssured (testing)

---

**Author**: Assessment Candidate  
**Created**: February 2024  
**Purpose**: Senior Backend Engineer Assessment
