# 🚀 Getting Started: Role-Based Authorization

## What's New?

Your system now supports **three user types** with different privileges:

```
┌─────────────────────────────────────────────────────┐
│                                                      │
│  ADMIN          MANAGER         SIMPLE_USER         │
│  ═════          ═══════         ════════════        │
│  Full Access    Management      Read-Only            │
│                                                      │
└─────────────────────────────────────────────────────┘
```

---

## Quick Start (5 Minutes)

### Step 1: Register a User with Role

```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin1",
    "password": "Admin@123",
    "email": "admin@example.com",
    "fullName": "Admin User",
    "role": "ADMIN"
  }'
```

**Valid Roles:**
- `"ADMIN"` - Full access
- `"MANAGER"` - Management privileges
- `"SIMPLE_USER"` - Read-only access

---

### Step 2: Login

```bash
curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin1",
    "password": "Admin@123"
  }'
```

**Response:**
```json
{
  "token": "550e8400-e29b-41d4-a716-446655440000",
  "user": {
    "id": 1,
    "username": "admin1",
    "email": "admin@example.com",
    "fullName": "Admin User",
    "role": "ADMIN"
  }
}
```

**Save the token!** You'll need it for API calls.

---

### Step 3: Use Token for API Calls

Add token to Authorization header:

```bash
curl -X GET http://localhost:9000/api/products \
  -H "Authorization: Bearer 550e8400-e29b-41d4-a716-446655440000"
```

---

## Create Test Users

### Admin User
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin1",
    "password": "Admin@123",
    "email": "admin@test.com",
    "fullName": "Admin User",
    "role": "ADMIN"
  }'
```

### Manager User
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "manager1",
    "password": "Manager@123",
    "email": "manager@test.com",
    "fullName": "Manager User",
    "role": "MANAGER"
  }'
```

### Simple User
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "user1",
    "password": "User@123",
    "email": "user@test.com",
    "fullName": "Simple User",
    "role": "SIMPLE_USER"
  }'
```

---

## Privilege Comparison

| Action | ADMIN | MANAGER | SIMPLE_USER |
|--------|-------|---------|-------------|
| **View Products** | ✅ | ✅ | ✅ |
| **Create Product** | ✅ | ✅ | ❌ |
| **Update Product** | ✅ | ✅ | ❌ |
| **Delete Product** | ✅ | ✅ | ❌ |
| **Delete All** | ✅ | ❌ | ❌ |
| **View Suppliers** | ✅ | ✅ | ✅ |
| **Create Supplier** | ✅ | ✅ | ❌ |
| **Update Supplier** | ✅ | ✅ | ❌ |
| **Delete Supplier** | ✅ | ❌ | ❌ |

---

## Common Operations

### What ADMIN Can Do

**Create Product:**
```bash
curl -X POST http://localhost:9000/api/products \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","sku":"LAP-001","category":"Electronics","price":1200,"stock":50}'
```
✅ **Result: 201 Created**

**Delete All Products:**
```bash
curl -X DELETE http://localhost:9000/api/products/clear-all \
  -H "Authorization: Bearer <admin-token>"
```
✅ **Result: 204 No Content**

---

### What MANAGER Can Do

**Create Product:**
```bash
curl -X POST http://localhost:9000/api/products \
  -H "Authorization: Bearer <manager-token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Phone","sku":"PHN-001","category":"Electronics","price":800,"stock":100}'
```
✅ **Result: 201 Created**

**Delete All Products:**
```bash
curl -X DELETE http://localhost:9000/api/products/clear-all \
  -H "Authorization: Bearer <manager-token>"
```
❌ **Result: 403 Forbidden**

---

### What SIMPLE_USER Can Do

**View Products:**
```bash
curl -X GET http://localhost:9000/api/products \
  -H "Authorization: Bearer <user-token>"
```
✅ **Result: 200 OK** (returns product list)

**Create Product:**
```bash
curl -X POST http://localhost:9000/api/products \
  -H "Authorization: Bearer <user-token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Tablet","sku":"TAB-001","category":"Electronics","price":500,"stock":30}'
```
❌ **Result: 403 Forbidden**
```json
{"error": "Access denied. Required roles: [ADMIN, MANAGER]"}
```

---

## Error Codes Reference

| Status | Meaning |
|--------|---------|
| **200** | OK - Operation successful |
| **201** | Created - Resource created |
| **401** | Unauthorized - Token missing/invalid |
| **403** | Forbidden - Role doesn't have permission |
| **404** | Not Found - Resource not found |

---

## Troubleshooting

### "Access denied. Required roles: [ADMIN, MANAGER]"
- **Problem:** Your user role is SIMPLE_USER, but endpoint requires ADMIN or MANAGER
- **Solution:** Use an ADMIN or MANAGER token, or ask admin to upgrade your role

### "No authentication token provided"
- **Problem:** Missing Authorization header
- **Solution:** Add `Authorization: Bearer <token>` to your request

### "Invalid or expired token"
- **Problem:** Token is invalid or session has expired
- **Solution:** Login again to get a new token

### "Username already exists"
- **Problem:** Username is already registered
- **Solution:** Use a different username

---

## API Endpoints Summary

### Authentication
- `POST /api/auth/register` - Register with role
- `POST /api/auth/login` - Get token
- `POST /api/auth/logout` - Logout
- `GET /api/auth/validate` - Validate token

### Products (all require token)
- `GET /api/products` - View all
- `POST /api/products` - Create (ADMIN, MANAGER)
- `PUT /api/products/{id}` - Update (ADMIN, MANAGER)
- `DELETE /api/products/{id}` - Delete (ADMIN, MANAGER)
- `DELETE /api/products/clear-all` - Delete all (ADMIN only)

### Suppliers (all require token)
- `GET /api/suppliers/all-supplier` - View all
- `POST /api/suppliers` - Create (ADMIN, MANAGER)
- `PUT /api/suppliers/{id}` - Update (ADMIN, MANAGER)
- `DELETE /api/suppliers/{id}` - Delete (ADMIN only)

---

## Testing Checklist

- [ ] Register ADMIN user
- [ ] Register MANAGER user
- [ ] Register SIMPLE_USER user
- [ ] Login with each role
- [ ] ADMIN: Create product (should work)
- [ ] MANAGER: Create product (should work)
- [ ] SIMPLE_USER: Create product (should fail)
- [ ] SIMPLE_USER: View products (should work)
- [ ] ADMIN: Delete all products (should work)
- [ ] MANAGER: Delete all products (should fail)

---

## Need Help?

Check these files for more details:

1. **ROLE_AUTH_QUICK_REFERENCE.md** - Quick reference for common operations
2. **ROLE_BASED_AUTHORIZATION.md** - Complete documentation
3. **IMPLEMENTATION_SUMMARY.md** - Implementation details and testing guide
4. **VISUAL_GUIDE.md** - Visual diagrams of the system

---

## Summary

✅ Register users with roles  
✅ Login to get token  
✅ Use token in API requests  
✅ System checks role automatically  
✅ Different endpoints have different requirements  

**That's it! Your role-based system is ready to use!** 🎉

