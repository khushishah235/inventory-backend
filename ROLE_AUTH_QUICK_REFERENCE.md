# Quick Reference: Role-Based Authorization

## Three User Roles

```
┌─────────────────────────────────────────────────────────────┐
│                    THREE USER ROLES                          │
├─────────────────────────────────────────────────────────────┤
│                                                               │
│  1️⃣  ADMIN                                                    │
│     • Full access to all features                            │
│     • Create, Read, Update, Delete everything                │
│     • Delete all resources at once                           │
│                                                               │
│  2️⃣  MANAGER                                                  │
│     • Manage products and suppliers                          │
│     • Create, Read, Update, Delete individual items          │
│     • Cannot delete all resources at once                    │
│     • Cannot delete suppliers                                │
│                                                               │
│  3️⃣  SIMPLE_USER                                              │
│     • View-only access                                       │
│     • Can only READ resources                                │
│     • Cannot create, update, or delete                       │
│                                                               │
└─────────────────────────────────────────────────────────────┘
```

---

## Registration

### With Role Selection
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "password": "john123456",
    "email": "john@example.com",
    "fullName": "John Doe",
    "role": "ADMIN"
  }'
```

### Valid Role Values
- `"ADMIN"` - Administrator
- `"MANAGER"` - Manager
- `"SIMPLE_USER"` - Simple User
- `null` or empty - Defaults to `SIMPLE_USER`

---

## Login

```bash
curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john",
    "password": "john123456"
  }'
```

**Response:**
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

## API Usage with Token

### Header Format
```
Authorization: Bearer <token>
```

### Example
```bash
curl -X GET http://localhost:9000/api/products \
  -H "Authorization: Bearer 550e8400-e29b-41d4-a716-446655440000"
```

---

## Product Endpoints Access Matrix

| Endpoint | Method | ADMIN | MANAGER | SIMPLE_USER |
|----------|--------|-------|---------|-------------|
| /api/products | GET | ✅ | ✅ | ✅ |
| /api/products | POST | ✅ | ✅ | ❌ |
| /api/products/{id} | GET | ✅ | ✅ | ✅ |
| /api/products/{id} | PUT | ✅ | ✅ | ❌ |
| /api/products/{id} | DELETE | ✅ | ✅ | ❌ |
| /api/products/clear-all | DELETE | ✅ | ❌ | ❌ |

---

## Supplier Endpoints Access Matrix

| Endpoint | Method | ADMIN | MANAGER | SIMPLE_USER |
|----------|--------|-------|---------|-------------|
| /api/suppliers/all-supplier | GET | ✅ | ✅ | ✅ |
| /api/suppliers | POST | ✅ | ✅ | ❌ |
| /api/suppliers/{id} | GET | ✅ | ✅ | ✅ |
| /api/suppliers/{id} | PUT | ✅ | ✅ | ❌ |
| /api/suppliers/{id} | DELETE | ✅ | ❌ | ❌ |

---

## Common Scenarios

### Scenario 1: Admin Creates Product
```bash
curl -X POST http://localhost:9000/api/products \
  -H "Authorization: Bearer <admin-token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","sku":"LAP-001","category":"Electronics","price":1200,"stock":50}'
```
✅ **Result: 201 Created**

---

### Scenario 2: Simple User Tries to Create Product
```bash
curl -X POST http://localhost:9000/api/products \
  -H "Authorization: Bearer <simple-user-token>" \
  -H "Content-Type: application/json" \
  -d '{"name":"Laptop","sku":"LAP-001","category":"Electronics","price":1200,"stock":50}'
```
❌ **Result: 403 Forbidden**
```json
{
  "error": "Access denied. Required roles: [ADMIN, MANAGER]"
}
```

---

### Scenario 3: Simple User Views Products (Allowed)
```bash
curl -X GET http://localhost:9000/api/products \
  -H "Authorization: Bearer <simple-user-token>"
```
✅ **Result: 200 OK** (returns product list)

---

### Scenario 4: Manager Tries to Delete All Products
```bash
curl -X DELETE http://localhost:9000/api/products/clear-all \
  -H "Authorization: Bearer <manager-token>"
```
❌ **Result: 403 Forbidden**
```json
{
  "error": "Access denied. Required roles: [ADMIN]"
}
```

---

## Error Codes

| Status | Meaning | Example |
|--------|---------|---------|
| **200** | OK | Access allowed, operation successful |
| **201** | Created | Resource created successfully |
| **401** | Unauthorized | Missing/invalid token |
| **403** | Forbidden | Token valid but role doesn't have permission |
| **404** | Not Found | Resource not found |

---

## Testing Users

### Create these users for testing:

```bash
# Admin User
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"Admin123","email":"admin@test.com","fullName":"Admin","role":"ADMIN"}'

# Manager User
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"manager","password":"Manager123","email":"manager@test.com","fullName":"Manager","role":"MANAGER"}'

# Simple User
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"user","password":"User123","email":"user@test.com","fullName":"User","role":"SIMPLE_USER"}'
```

---

## Key Points

✅ **Role is specified during registration**
✅ **Token sent in Authorization header**
✅ **System checks role before allowing access**
✅ **Different endpoints have different role requirements**
✅ **403 Forbidden = Access denied due to role**
✅ **401 Unauthorized = Token invalid/missing**

---

**System is ready to use with three distinct user roles!** 🎉

