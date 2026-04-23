# Quick Start: Registration & Login

## 🚀 Quick Reference

### Registration (Create New Account)
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "password": "john123456",
    "email": "john@example.com",
    "fullName": "John Doe"
  }'
```

**Response (Success):**
```json
{
  "message": "Registration successful",
  "user": {
    "id": 1,
    "username": "john",
    "email": "john@example.com",
    "fullName": "John Doe",
    "role": "ADMIN"
  }
}
```

---

### Login (Get Authentication Token)
```bash
curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "password": "john123456"
  }'
```

**Response (Success):**
```json
{
  "token": "550e8400-e29b-41d4-a716-446655440000",
  "user": {
    "id": 1,
    "username": "john",
    "email": "john@example.com",
    "fullName": "John Doe",
    "role": "ADMIN"
  }
}
```

---

### Use Token for API Calls
```bash
# Use the token received from login in the Authorization header
curl -H "Authorization: Bearer 550e8400-e29b-41d4-a716-446655440000" \
  http://localhost:9000/api/products
```

---

## ✅ Validation Rules

| Field | Rules |
|-------|-------|
| **username** | Unique, required, alphanumeric recommended |
| **password** | Min 6 characters, required |
| **email** | Unique, valid email format, required |
| **fullName** | Any text, required |

---

## ❌ Common Errors

### Error: "Username already exists"
- **Cause:** Username already registered in system
- **Solution:** Choose a different username

### Error: "Email already registered"
- **Cause:** Email already used in system
- **Solution:** Use different email address

### Error: "Password must be at least 6 characters long"
- **Cause:** Password too short
- **Solution:** Use password with 6+ characters

### Error: "Invalid username or password"
- **Cause:** Credentials don't match any registered user
- **Solution:** Check username and password, or register new account

### Error: "Username, password, email, and full name are required"
- **Cause:** Missing one or more required fields
- **Solution:** Provide all four fields in request

---

## 📊 Status Codes

| Code | Meaning |
|------|---------|
| **200** | OK - Request successful (login, validate, logout) |
| **201** | Created - Registration successful |
| **400** | Bad Request - Validation error (duplicate, missing fields) |
| **401** | Unauthorized - Invalid credentials or token |
| **500** | Internal Server Error - Server problem |

---

## 🔐 Security Features

✅ **BCrypt Password Hashing** - Passwords never stored as plain text  
✅ **Unique Constraints** - Username and email must be unique  
✅ **Password Length Validation** - Minimum 6 characters  
✅ **Input Trimming** - Whitespace removed before validation  
✅ **Session Tokens** - Unique tokens for each login  
✅ **Server-Side Validation** - All checks on backend  

---

## 🧪 Full Testing Flow

### Step 1: Register User
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "test12345",
    "email": "test@example.com",
    "fullName": "Test User"
  }'
```

### Step 2: Login with Registered Credentials
```bash
TOKEN=$(curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"test12345"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

echo "Token: $TOKEN"
```

### Step 3: Use Token to Access Protected Endpoint
```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:9000/api/products
```

### Step 4: Logout
```bash
curl -X POST http://localhost:9000/api/logout \
  -H "Authorization: Bearer $TOKEN"
```

---

## 🎯 Key Features

| Feature | Details |
|---------|---------|
| **No Hardcoded Users** | All users created via registration endpoint |
| **Dynamic User Management** | Users stored in database (users table) |
| **Secure Passwords** | BCrypt hashing with salt |
| **Validation** | Server-side validation on all fields |
| **Session Tokens** | UUID-based session tokens |
| **Error Handling** | Clear error messages for all scenarios |

---

## 📚 Related Files

- `AuthController.java` - Registration and login endpoints
- `AuthService.java` - Business logic for authentication
- `User.java` - User model (entity)
- `UserRepository.java` - Database queries
- `DataInitializer.java` - Application startup (now empty)
- `BACKEND_AUTHENTICATION.md` - Detailed documentation
- `REGISTRATION_IMPLEMENTATION.md` - Complete implementation guide

---

## 💡 Frontend Integration Example

```javascript
import React, { useState } from 'react';

function AuthPage() {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [email, setEmail] = useState('');
  const [fullName, setFullName] = useState('');

  const handleRegister = async () => {
    try {
      const response = await fetch('http://localhost:9000/api/auth/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password, email, fullName })
      });
      const data = await response.json();
      
      if (response.ok) {
        console.log('Registration successful:', data.user);
      } else {
        console.error('Registration error:', data.error);
      }
    } catch (error) {
      console.error('Network error:', error);
    }
  };

  const handleLogin = async () => {
    try {
      const response = await fetch('http://localhost:9000/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
      });
      const data = await response.json();
      
      if (response.ok) {
        localStorage.setItem('auth_token', data.token);
        localStorage.setItem('user', JSON.stringify(data.user));
        console.log('Login successful!');
      } else {
        console.error('Login error:', data.error);
      }
    } catch (error) {
      console.error('Network error:', error);
    }
  };

  return (
    <div>
      {/* Registration Form */}
      <div>
        <h2>Register</h2>
        <input placeholder="Username" value={username} onChange={(e) => setUsername(e.target.value)} />
        <input placeholder="Email" value={email} onChange={(e) => setEmail(e.target.value)} />
        <input placeholder="Password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
        <input placeholder="Full Name" value={fullName} onChange={(e) => setFullName(e.target.value)} />
        <button onClick={handleRegister}>Register</button>
      </div>

      {/* Login Form */}
      <div>
        <h2>Login</h2>
        <input placeholder="Username" value={username} onChange={(e) => setUsername(e.target.value)} />
        <input placeholder="Password" type="password" value={password} onChange={(e) => setPassword(e.target.value)} />
        <button onClick={handleLogin}>Login</button>
      </div>
    </div>
  );
}

export default AuthPage;
```

---

## ✨ Summary

The registration and login system is now fully implemented and ready to use:

- ✅ **Register** new users via `/api/auth/register`
- ✅ **Login** with credentials via `/api/auth/login`
- ✅ **Secure** password storage with BCrypt
- ✅ **Validate** all user inputs server-side
- ✅ **Token** based authentication for API access

**Start by registering a new user, then use the token for API calls!**

