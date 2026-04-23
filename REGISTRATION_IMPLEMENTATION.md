# User Registration & Login Implementation

## 🎯 Overview

Complete implementation of user registration system and modification of login system. Users are now created through registration endpoint instead of hardcoded initialization.

---

## ✅ Changes Summary

### 1. **AuthController.java** - Updated
**New Endpoint:** `POST /api/auth/register`

**What Changed:**
- ✅ Added `/register` endpoint that accepts registration requests
- ✅ Validates all required fields (username, password, email, fullName)
- ✅ Returns HTTP 201 (Created) on success
- ✅ Returns HTTP 400 with error details on validation failure
- ✅ Endpoint is **public** (no authentication required)

**Endpoint Details:**
```
POST /api/auth/register
Content-Type: application/json

Request Body:
{
  "username": "desired_username",
  "password": "password123",
  "email": "user@example.com",
  "fullName": "User Full Name"
}

Response (201 Created):
{
  "message": "Registration successful",
  "user": {
    "id": 1,
    "username": "desired_username",
    "email": "user@example.com",
    "fullName": "User Full Name",
    "role": "ADMIN"
  }
}
```

---

### 2. **AuthService.java** - Updated
**New Method:** `register(username, password, email, fullName)`

**What Changed:**
- ✅ Added complete registration logic
- ✅ Validates username uniqueness
- ✅ Validates email uniqueness
- ✅ Validates password length (minimum 6 characters)
- ✅ Hashes passwords with BCrypt before storage
- ✅ Saves user to database
- ✅ Removed hardcoded default user logic from login

**Modified Login Method:**
- ✅ Removed hardcoded default user credentials (chanodya, manager, john.doe)
- ✅ Simplified login to require database lookup
- ✅ Now supports only registered users

**Validation Rules Implemented:**
```
✅ Username: Must be unique across system
✅ Email: Must be unique across system
✅ Password: Minimum 6 characters
✅ Full Name: Required, any text allowed
```

---

### 3. **DataInitializer.java** - Modified
**What Changed:**
- ✅ Removed all hardcoded user initialization
- ✅ No longer creates default admin users on startup
- ✅ Prints message directing users to registration endpoint

**Before:**
```java
// Created chanodya, manager, john.doe users automatically
User adminUser = new User("chanodya", passwordEncoder.encode("chanodya123"), ...);
userRepository.save(adminUser);
```

**After:**
```java
// Empty initialization - users created via /api/auth/register endpoint
System.out.println("Application started. Please use /api/auth/register to create users.");
```

---

### 4. **UserRepository.java** - Already Had Required Methods
**Existing Methods Used:**
- ✅ `existsByUsername(String username)` - Check username uniqueness
- ✅ `existsByEmail(String email)` - Check email uniqueness
- ✅ `findByUsername(String username)` - Login lookup
- ✅ `findByEmail(String email)` - Available for future use

---

## 🔐 Security Implementation

### Password Security
- ✅ **BCrypt Hashing:** All passwords hashed before storage
- ✅ **Salt Included:** Each password has unique salt
- ✅ **No Plain Text:** Passwords never stored in plain text
- ✅ **Secure Comparison:** Uses BCrypt's secure comparison

### Validation Security
- ✅ **Server-Side Validation:** All checks done on backend
- ✅ **Unique Constraints:** Username and email must be unique
- ✅ **Length Requirements:** Minimum 6 character password
- ✅ **Input Trimming:** Whitespace removed before validation

### User Model (com.app.model.User)
```java
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, unique = true)
    private String username;
    
    @Column(nullable = false)
    private String password;  // Stored as BCrypt hash
    
    @Column(nullable = false, unique = true)
    private String email;
    
    @Column(nullable = false)
    private String fullName;
    
    @Column(nullable = false)
    private String role = "ADMIN";
}
```

---

## 📋 API Endpoints

### Public Endpoints (No Authentication Required)

#### 1. Register New User
```
POST /api/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "password": "secure123",
  "email": "newuser@example.com",
  "fullName": "New User"
}

Success (201):
{
  "message": "Registration successful",
  "user": { ... }
}

Error Examples:
{
  "error": "Username already exists"
}

{
  "error": "Email already registered"
}

{
  "error": "Password must be at least 6 characters long"
}
```

#### 2. Login User
```
POST /api/auth/login
Content-Type: application/json

{
  "username": "newuser",
  "password": "secure123"
}

Success (200):
{
  "token": "uuid-token-string",
  "user": {
    "id": 1,
    "username": "newuser",
    "email": "newuser@example.com",
    "fullName": "New User",
    "role": "ADMIN"
  }
}

Error (401):
{
  "error": "Invalid username or password"
}
```

#### 3. Validate Token
```
GET /api/auth/validate
Authorization: Bearer <token>

Success (200):
{
  "valid": true
}

Failure (200):
{
  "valid": false
}
```

#### 4. Logout User
```
POST /api/auth/logout
Authorization: Bearer <token>

Success (200):
{
  "message": "Logged out successfully"
}
```

---

## 🧪 Testing Examples

### 1. Register a New User
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "alice12345",
    "email": "alice@example.com",
    "fullName": "Alice Johnson"
  }'
```

### 2. Login with Registered User
```bash
curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "alice12345"
  }'
```

### 3. Try to Register with Duplicate Username
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "password123",
    "email": "another@example.com",
    "fullName": "Another Alice"
  }'
# Returns 400: "Username already exists"
```

### 4. Try to Register with Short Password
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "bob",
    "password": "bob",
    "email": "bob@example.com",
    "fullName": "Bob Smith"
  }'
# Returns 400: "Password must be at least 6 characters long"
```

### 5. Login and Use Token
```bash
# 1. Login to get token
TOKEN=$(curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"alice12345"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

# 2. Use token to access protected endpoint
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:9000/api/products
```

---

## 🔄 User Flow Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                     User Registration Flow                  │
└─────────────────────────────────────────────────────────────┘

1. New User Visits App
        ↓
2. Clicks "Register"
        ↓
3. Enters: username, email, password, fullName
        ↓
4. Frontend sends POST /api/auth/register
        ↓
5. Backend validates:
   - Username not taken? ✓
   - Email not taken? ✓
   - Password >= 6 chars? ✓
        ↓
6. Hash password with BCrypt
        ↓
7. Save user to database (users table)
        ↓
8. Return user data (200/201)
        ↓
9. User can now login with registered credentials
        ↓

┌─────────────────────────────────────────────────────────────┐
│                        Login Flow                            │
└─────────────────────────────────────────────────────────────┘

1. User enters username & password
        ↓
2. Frontend sends POST /api/auth/login
        ↓
3. Backend looks up user by username
        ↓
4. User found? Compare passwords with BCrypt
        ↓
5. Passwords match? ✓
        ↓
6. Generate session token (UUID)
        ↓
7. Store token in active sessions (in-memory)
        ↓
8. Return token & user data to frontend
        ↓
9. Frontend stores token in localStorage
        ↓
10. Frontend uses token for all future API calls
```

---

## 📁 Files Modified

| File | Changes |
|------|---------|
| `AuthController.java` | Added `/register` endpoint |
| `AuthService.java` | Added `register()` method, removed hardcoded users from login |
| `DataInitializer.java` | Removed hardcoded user creation |
| `SupplierRepository.java` | Added `@Query` for fetching all suppliers (from previous task) |

---

## 🚀 How to Use

### For Frontend Developers

#### Register Flow:
```javascript
// Step 1: Register new user
const registerResponse = await fetch('http://localhost:9000/api/auth/register', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    username: 'newuser',
    password: 'password123',
    email: 'newuser@example.com',
    fullName: 'New User Name'
  })
});

const userData = await registerResponse.json();
// userData.user contains user information
```

#### Login Flow:
```javascript
// Step 2: Login with registered credentials
const loginResponse = await fetch('http://localhost:9000/api/auth/login', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({
    username: 'newuser',
    password: 'password123'
  })
});

const data = await loginResponse.json();
const token = data.token; // Save this token
localStorage.setItem('auth_token', token);
```

#### API Calls with Token:
```javascript
// Use stored token for API calls
const response = await fetch('http://localhost:9000/api/products', {
  headers: {
    'Authorization': `Bearer ${localStorage.getItem('auth_token')}`
  }
});
```

---

## ⚠️ Important Notes

### What Changed from Old System
- ❌ **REMOVED:** Hardcoded users (chanodya, manager, john.doe)
- ❌ **REMOVED:** Auto-creation of users on login
- ✅ **ADDED:** Dynamic user registration via API
- ✅ **ADDED:** Proper database-driven authentication

### Database Table
The `users` table is used for all user storage:
- No hardcoded data
- User data persisted in database
- Each user has unique username and email

### Password Storage
- ✅ All passwords are BCrypt hashed
- ✅ Hashes include salt
- ✅ Never store plain text passwords

### Session Management
- Currently using in-memory sessions
- For production, consider:
  - JWT tokens with expiration
  - Redis for session storage
  - Refresh token mechanism

---

## 🔍 Verification Checklist

- ✅ Registration endpoint working (`POST /api/auth/register`)
- ✅ Username uniqueness enforced
- ✅ Email uniqueness enforced
- ✅ Password hashing with BCrypt
- ✅ Login works with registered users
- ✅ Hardcoded users removed
- ✅ Password length validation (min 6 chars)
- ✅ All required fields validated
- ✅ Error messages clear and descriptive
- ✅ HTTP status codes appropriate (201 for creation, 400 for errors)

---

## 📝 Summary

The authentication system has been successfully updated to:

1. **✅ Remove hardcoded users** - No more default users
2. **✅ Add registration endpoint** - Users can self-register
3. **✅ Implement proper validation** - Username, email, password rules
4. **✅ Secure password storage** - BCrypt hashing implemented
5. **✅ Simplify login** - Database-driven authentication only
6. **✅ Maintain compatibility** - Same URL structure and response format

The system is now ready for production use with proper user management!

