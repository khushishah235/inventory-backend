# Backend Authentication Enforcement

## ✅ Implementation Complete with Registration!

### What Was Fixed

**Problem:** Backend API endpoints were publicly accessible - anyone could call them directly without authentication. Additionally, users were hardcoded in the system.

**Solution:** 
- Added server-side authentication interceptor that validates tokens on every request
- Implemented user registration feature for dynamic user creation
- Removed hardcoded user initialization

---

## How It Works

### 1. Authentication Interceptor (`AuthInterceptor.java`)

The interceptor runs **BEFORE** every API request and:

1. **Checks the request path:**
   - If path starts with `/api/auth/` → **ALLOW** (login/logout/validate are public)
   - Otherwise → **REQUIRE AUTHENTICATION**

2. **Extracts token from header:**
   - Looks for `Authorization: Bearer <token>` header
   - If missing → Returns **401 Unauthorized**

3. **Validates token:**
   - Uses `AuthService.isTokenValid()` to check token
   - If invalid → Returns **401 Unauthorized**
   - If valid → **ALLOWS** request to proceed to controller

### 2. Registration (`WebConfig.java`)

The interceptor is registered to protect:
- **All `/api/**` endpoints** (except `/api/auth/**`)
- Automatically runs on every request

### 3. Frontend Integration (`frontend/src/utils/api.js`)

Created centralized API utility that:
- Automatically adds `Authorization: Bearer <token>` header to all requests
- Gets token from `localStorage.getItem('auth_token')`
- Handles 401 errors (clears auth and redirects)

---

## Security Flow

```
1. User registers → Creates account → Gets stored in database
2. User logs in → Credentials validated → Gets token → Stored in localStorage
3. Frontend makes API request → api.js adds "Authorization: Bearer <token>"
4. Request reaches backend → AuthInterceptor checks token
5. If valid → Request proceeds to controller ✅
6. If invalid → Returns 401 Unauthorized ❌
```

---

## User Registration

### Registration Process

The new registration system allows users to create their own accounts. Here's how it works:

#### Request Format:
```bash
POST /api/auth/register
Content-Type: application/json

{
  "username": "desired_username",
  "password": "password123",
  "email": "user@example.com",
  "fullName": "User's Full Name"
}
```

#### Validation Rules:
- ✅ **Username:** Must be unique (not already registered)
- ✅ **Password:** Minimum 6 characters (hashed with BCrypt before storage)
- ✅ **Email:** Must be unique (not already registered)
- ✅ **Full Name:** Required, any text

#### Response on Success (201 Created):
```json
{
  "message": "Registration successful",
  "user": {
    "id": 1,
    "username": "desired_username",
    "email": "user@example.com",
    "fullName": "User's Full Name",
    "role": "ADMIN"
  }
}
```

#### Error Responses:
```json
// Username already exists
{
  "error": "Username already exists"
}

// Email already registered
{
  "error": "Email already registered"
}

// Password too short
{
  "error": "Password must be at least 6 characters long"
}

// Missing fields
{
  "error": "Username, password, email, and full name are required"
}
```

### Implementation Details

**Files Modified:**
- `AuthController.java` - Added `/api/auth/register` endpoint
- `AuthService.java` - Added `register()` method with validation
- `DataInitializer.java` - Removed hardcoded user initialization

**Security Features:**
- ✅ BCrypt password hashing (passwords never stored in plain text)
- ✅ Unique username validation
- ✅ Unique email validation
- ✅ Password length validation
- ✅ Server-side validation (not just frontend)

---

## Protected Endpoints

**All these endpoints now require authentication:**
- ✅ `/api/products/**` - Product management
- ✅ `/api/purchase-orders/**` - Purchase order management
- ✅ `/api/suppliers/**` - Supplier management
- ✅ `/api/dashboard/**` - Dashboard statistics
- ✅ `/api/notifications/**` - Notifications

**Public endpoints (no authentication required):**
- ✅ `/api/auth/register` - User registration (NEW)
- ✅ `/api/auth/login` - User login
- ✅ `/api/auth/logout` - User logout
- ✅ `/api/auth/validate` - Token validation

---

## Testing

### Test 1: Registration (Create New User)
```bash
# Register a new user
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username":"newuser",
    "password":"password123",
    "email":"newuser@example.com",
    "fullName":"New User Name"
  }'
```

**Expected Response:**
```json
{
  "message": "Registration successful",
  "user": {
    "id": 1,
    "username": "newuser",
    "email": "newuser@example.com",
    "fullName": "New User Name",
    "role": "ADMIN"
  }
}
```

### Test 2: Login (Get Authentication Token)
```bash
# Login with registered user credentials
curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username":"newuser",
    "password":"password123"
  }'
```

**Expected Response:**
```json
{
  "token": "uuid-token-here",
  "user": {
    "id": 1,
    "username": "newuser",
    "email": "newuser@example.com",
    "fullName": "New User Name",
    "role": "ADMIN"
  }
}
```

### Test 3: Without Token (Should Fail)
```bash
# This should return 401 Unauthorized
curl http://localhost:8080/api/products
```

**Expected Response:**
```json
{
  "error": "Authentication required. Please provide a valid token."
}
```

### Test 4: With Invalid Token (Should Fail)
```bash
# This should return 401 Unauthorized
curl -H "Authorization: Bearer invalid_token" http://localhost:8080/api/products
```

**Expected Response:**
```json
{
  "error": "Invalid or expired token. Please login again."
}
```

### Test 5: With Valid Token (Should Work)
```bash
# 1. Register and login to get token
TOKEN=$(curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"newuser","password":"password123"}' \
  | jq -r '.token')

# 2. Use token to access protected endpoint
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/products
```

**Expected:** Returns product data ✅


---

## Frontend Updates Needed

### ✅ Already Updated:
- `Dashboard.jsx` - Uses `api.get()` utility
- `PurchaseOrders.jsx` - Uses `api.get()`, `api.post()`, `api.delete()`

### ⚠️ Still Need Updates:
Other pages that make API calls should be updated to use the `api` utility:

**Files to update:**
- `Inventory.jsx`
- `Suppliers.jsx`
- `ProductGallery.jsx`
- `StockHistory.jsx`
- `SupplierTracking.jsx`
- `GoodsReceived.jsx`
- `Reports.jsx`
- `Notifications.jsx`

**How to update:**

**Before:**
```javascript
const response = await fetch('http://localhost:9000/api/products');
const data = await response.json();
```

**After:**
```javascript
import api from '../utils/api';

const data = await api.get('/api/products');
```

The `api` utility automatically:
- Adds `Authorization: Bearer <token>` header
- Handles errors (including 401)
- Returns parsed JSON

---

## Security Benefits

### ✅ Before Fix:
- ❌ Anyone could call APIs directly
- ❌ No server-side protection
- ❌ Frontend protection could be bypassed

### ✅ After Fix:
- ✅ All endpoints require valid token
- ✅ Server-side authentication enforced
- ✅ Direct API calls are blocked without token
- ✅ Frontend and backend security aligned

---

## Important Notes

1. **Token Storage:** Tokens are stored in `localStorage` (frontend)
2. **Token Validation:** Backend validates tokens using `AuthService`
3. **Session Management:** Uses in-memory sessions (consider Redis for production)
4. **CORS:** Configured to allow requests from `http://localhost:5173`

---

## Production Considerations

For production, consider:
1. **JWT Tokens:** Replace in-memory sessions with JWT tokens
2. **Token Expiration:** Add expiration time to tokens
3. **Refresh Tokens:** Implement token refresh mechanism
4. **Redis:** Use Redis for session storage (scalability)
5. **HTTPS:** Always use HTTPS in production
6. **Rate Limiting:** Add rate limiting to prevent brute force

---

## Troubleshooting

### Problem: All API calls return 401
**Solution:** Make sure frontend is sending `Authorization` header. Use `api` utility instead of direct `fetch()`.

### Problem: Login works but other endpoints fail
**Solution:** Check that token is being stored in `localStorage` and `api` utility is reading it.

### Problem: CORS errors
**Solution:** Verify `WebConfig.java` has correct CORS configuration for your frontend URL.

---

## Summary

✅ **Backend authentication enforcement is now active!**

- All API endpoints (except `/api/auth/*`) require authentication
- Server-side validation prevents unauthorized access
- Frontend automatically sends tokens via `api` utility
- Security is enforced at both frontend and backend levels

The application is now significantly more secure! 🔒

