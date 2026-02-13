# Postman Testing Guide

Complete guide to testing the API with Postman.

## 📥 Import Collection

### Option 1: Import JSON File

1. Open Postman
2. Click **Import** (top left)
3. Drag and drop `postman_collection.json`
4. Click **Import**

## 📋 API Requests

### 1. Health Check (Public)

**Purpose:** Verify the application is running
```
Method: GET
URL: {{baseUrl}}/api/public/health
Headers: None
Body: None
```

**Expected Response (200 OK):**
```json
{
    "status": "UP",
    "message": "Application is running"
}
```

---

### 2. Login as User

**Purpose:** Get JWT token for regular user
```
Method: POST
URL: {{baseUrl}}/api/auth/login
Headers:
  Content-Type: application/json
Body (raw JSON):
{
  "username": "user",
  "password": "password"
}
```

**Expected Response (200 OK):**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJ1c2VyIiwidXNlcklkIjoxLCJyb2xlcyI6WyJST0xFX1VTRVIiXSwiaWF0IjoxNzA3ODM2NDAwLCJleHAiOjE3MDc5MjI4MDB9.abc123...",
    "type": "Bearer",
    "userId": 1,
    "username": "user",
    "roles": ["ROLE_USER"]
}
```

**Tests Tab (auto-save token):**
```javascript
pm.test("Status is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Token exists", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.token).to.exist;
});

// Save token to environment
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("userToken", jsonData.token);
    console.log("User token saved: " + jsonData.token.substring(0, 20) + "...");
}
```

---

### 3. Login as Admin

**Purpose:** Get JWT token for admin user
```
Method: POST
URL: {{baseUrl}}/api/auth/login
Headers:
  Content-Type: application/json
Body (raw JSON):
{
  "username": "admin",
  "password": "admin"
}
```

**Expected Response (200 OK):**
```json
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "type": "Bearer",
    "userId": 2,
    "username": "admin",
    "roles": ["ROLE_USER", "ROLE_ADMIN"]
}
```

**Tests Tab (auto-save token):**
```javascript
pm.test("Status is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Has admin role", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.roles).to.include("ROLE_ADMIN");
});

// Save token to environment
if (pm.response.code === 200) {
    var jsonData = pm.response.json();
    pm.environment.set("adminToken", jsonData.token);
    console.log("Admin token saved");
}
```

---

### 4. Login with Invalid Credentials

**Purpose:** Test authentication failure
```
Method: POST
URL: {{baseUrl}}/api/auth/login
Headers:
  Content-Type: application/json
Body (raw JSON):
{
  "username": "user",
  "password": "wrongpassword"
}
```

**Expected Response (401 Unauthorized):**
```json
{
    "timestamp": "2024-02-13T10:30:00",
    "status": 401,
    "error": "Unauthorized",
    "message": "Invalid username or password.",
    "path": "/api/auth/login"
}
```

**Tests Tab:**
```javascript
pm.test("Status is 401", function () {
    pm.response.to.have.status(401);
});

pm.test("Error message present", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.message).to.exist;
});
```

---

### 5. Get Current User Profile

**Purpose:** Test authenticated endpoint
```
Method: GET
URL: {{baseUrl}}/api/user/me
Headers:
  Authorization: Bearer {{userToken}}
Body: None
```

**Expected Response (200 OK):**
```json
{
    "id": 1,
    "username": "user",
    "roles": ["ROLE_USER"],
    "enabled": true
}
```

**Tests Tab:**
```javascript
pm.test("Status is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("Username is correct", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.username).to.eql("user");
});
```

---

### 6. Get Profile Without Token (Should Fail)

**Purpose:** Test 401 error
```
Method: GET
URL: {{baseUrl}}/api/user/me
Headers: None
Body: None
```

**Expected Response (401 Unauthorized):**
```json
{
    "timestamp": "2024-02-13T10:30:00",
    "status": 401,
    "error": "Unauthorized",
    "message": "Authentication required. Please provide valid credentials.",
    "path": "/api/user/me"
}
```

---

### 7. Get All Users (Admin Only)

**Purpose:** Test admin endpoint with admin token
```
Method: GET
URL: {{baseUrl}}/api/admin/users
Headers:
  Authorization: Bearer {{adminToken}}
Body: None
```

**Expected Response (200 OK):**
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

**Tests Tab:**
```javascript
pm.test("Status is 200", function () {
    pm.response.to.have.status(200);
});

pm.test("At least 2 users", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.length).to.be.at.least(2);
});
```

---

### 8. Get All Users with User Token (Should Fail)

**Purpose:** Test 403 error (forbidden)
```
Method: GET
URL: {{baseUrl}}/api/admin/users
Headers:
  Authorization: Bearer {{userToken}}
Body: None
```

**Expected Response (403 Forbidden):**
```json
{
    "timestamp": "2024-02-13T10:30:00",
    "status": 403,
    "error": "Forbidden",
    "message": "You do not have permission to access this resource.",
    "path": "/api/admin/users"
}
```

**Tests Tab:**
```javascript
pm.test("Status is 403", function () {
    pm.response.to.have.status(403);
});
```

---

### 9. Get All Users Without Token (Should Fail)

**Purpose:** Test 401 error
```
Method: GET
URL: {{baseUrl}}/api/admin/users
Headers: None
Body: None
```

**Expected Response (401 Unauthorized)**

---

## 🎯 Testing Workflow

### Complete Test Sequence

1. **Health Check** → Verify app is running
2. **Login as User** → Get user token (saved automatically)
3. **Get User Profile** → Test authenticated endpoint
4. **Try Admin Endpoint with User Token** → Expect 403
5. **Login as Admin** → Get admin token (saved automatically)
6. **Get All Users with Admin Token** → Expect 200
7. **Test Invalid Credentials** → Expect 401
8. **Test Endpoints Without Token** → Expect 401

## 🐛 Troubleshooting

### Connection Refused
- ✅ Check if application is running
- ✅ Verify port 8080 is correct
- ✅ Check baseUrl in environment

### 401 on Protected Endpoints
- ✅ Login first to get a token
- ✅ Check token is saved in environment
- ✅ Verify Authorization header format: `Bearer {token}`

### Token Expired
- ✅ Tokens expire after 24 hours (default)
- ✅ Login again to get a new token

### 403 on Admin Endpoint
- ✅ Make sure you're using adminToken, not userToken
- ✅ Verify the admin user has ROLE_ADMIN
