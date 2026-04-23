# Role-Based Authorization System

## Overview
The system now supports **three user roles** with different privileges:

1. **ADMIN** - Full administrative access
2. **MANAGER** - Can manage resources (create, update, delete)
3. **SIMPLE_USER** - View-only access (can only read)

---

## User Roles & Privileges

### 1. ADMIN Role
**Privileges:**
- ✅ View all resources (Products, Suppliers, Purchase Orders)
- ✅ Create new products and suppliers
- ✅ Update existing products and suppliers
- ✅ Delete any resource
- ✅ Delete all products/suppliers at once

**Endpoints Access:**
- `GET /api/products` ✅
- `POST /api/products` ✅
- `PUT /api/products/{id}` ✅
- `DELETE /api/products/{id}` ✅
- `DELETE /api/products/clear-all` ✅ (Only ADMIN)
- `GET /api/suppliers/all-supplier` ✅
- `POST /api/suppliers` ✅
- `PUT /api/suppliers/{id}` ✅
- `DELETE /api/suppliers/{id}` ✅ (Only ADMIN)

---

### 2. MANAGER Role
**Privileges:**
- ✅ View all resources (Products, Suppliers, Purchase Orders)
- ✅ Create new products and suppliers
- ✅ Update existing products and suppliers
- ✅ Delete individual resources
- ❌ Cannot delete all products/suppliers at once

**Endpoints Access:**
- `GET /api/products` ✅
- `POST /api/products` ✅
- `PUT /api/products/{id}` ✅
- `DELETE /api/products/{id}` ✅
- `DELETE /api/products/clear-all` ❌ (403 Forbidden)
- `GET /api/suppliers/all-supplier` ✅
- `POST /api/suppliers` ✅
- `PUT /api/suppliers/{id}` ✅
- `DELETE /api/suppliers/{id}` ❌ (403 Forbidden)

---

### 3. SIMPLE_USER Role
**Privileges:**
- ✅ View all resources (Products, Suppliers, Purchase Orders)
- ❌ Cannot create, update, or delete anything

**Endpoints Access:**
- `GET /api/products` ✅
- `POST /api/products` ❌ (403 Forbidden)
- `PUT /api/products/{id}` ❌ (403 Forbidden)
- `DELETE /api/products/{id}` ❌ (403 Forbidden)
- `GET /api/suppliers/all-supplier` ✅
- `POST /api/suppliers` ❌ (403 Forbidden)
- `PUT /api/suppliers/{id}` ❌ (403 Forbidden)
- `DELETE /api/suppliers/{id}` ❌ (403 Forbidden)

---

## Registration with Role Selection

### Request Format
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john123",
    "password": "Pass@123",
    "email": "john@example.com",
    "fullName": "John Doe",
    "role": "ADMIN"
  }'
```

### Valid Roles During Registration
- `"ADMIN"` - Full access
- `"MANAGER"` - Management access
- `"SIMPLE_USER"` - Read-only access
- `null` or empty - Defaults to `SIMPLE_USER`

### Response (201 Created)
```json
{
  "message": "Registration successful",
  "user": {
    "id": 1,
    "username": "john123",
    "email": "john@example.com",
    "fullName": "John Doe",
    "role": "ADMIN"
  }
}
```

---

## Login Flow

### Step 1: Login
```bash
curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "john123",
    "password": "Pass@123"
  }'
```

### Step 2: Receive Token
```json
{
  "token": "550e8400-e29b-41d4-a716-446655440000",
  "user": {
    "id": 1,
    "username": "john123",
    "email": "john@example.com",
    "fullName": "John Doe",
    "role": "ADMIN"
  }
}
```

### Step 3: Use Token in API Calls
```bash
curl -X GET http://localhost:9000/api/products \
  -H "Authorization: Bearer 550e8400-e29b-41d4-a716-446655440000"
```

---

## Example Scenarios

### Scenario 1: Admin Creating a Product
```bash
curl -X POST http://localhost:9000/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{
    "name": "Laptop",
    "sku": "LAP-001",
    "category": "Electronics",
    "price": 1200.00,
    "stock": 50
  }'
```
**Response:** ✅ 201 Created

---

### Scenario 2: Manager Creating a Product
```bash
curl -X POST http://localhost:9000/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <manager-token>" \
  -d '{
    "name": "Phone",
    "sku": "PHN-001",
    "category": "Electronics",
    "price": 800.00,
    "stock": 100
  }'
```
**Response:** ✅ 201 Created

---

### Scenario 3: Simple User Trying to Create a Product
```bash
curl -X POST http://localhost:9000/api/products \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <simple-user-token>" \
  -d '{
    "name": "Tablet",
    "sku": "TAB-001",
    "category": "Electronics",
    "price": 500.00,
    "stock": 30
  }'
```
**Response:** ❌ 403 Forbidden
```json
{
  "error": "Access denied. Required roles: [ADMIN, MANAGER]"
}
```

---

### Scenario 4: Simple User Viewing Products (Allowed)
```bash
curl -X GET http://localhost:9000/api/products \
  -H "Authorization: Bearer <simple-user-token>"
```
**Response:** ✅ 200 OK (returns all products)

---

### Scenario 5: Manager Trying to Delete All Products
```bash
curl -X DELETE http://localhost:9000/api/products/clear-all \
  -H "Authorization: Bearer <manager-token>"
```
**Response:** ❌ 403 Forbidden
```json
{
  "error": "Access denied. Required roles: [ADMIN]"
}
```

---

### Scenario 6: Admin Deleting All Products
```bash
curl -X DELETE http://localhost:9000/api/products/clear-all \
  -H "Authorization: Bearer <admin-token>"
```
**Response:** ✅ 204 No Content

---

## Error Responses

### 1. Missing Token
```json
{
  "error": "No authentication token provided"
}
```
**Status:** 401 Unauthorized

### 2. Invalid Token
```json
{
  "error": "Invalid or expired token"
}
```
**Status:** 401 Unauthorized

### 3. Insufficient Permissions
```json
{
  "error": "Access denied. Required roles: [ADMIN]"
}
```
**Status:** 403 Forbidden

---

## Implementation Details

### How It Works:
1. **Registration** - User specifies desired role
2. **Role Validation** - System validates and assigns role
3. **Login** - User receives token with their role
4. **API Requests** - Token sent in `Authorization: Bearer <token>` header
5. **Interceptor** - `RoleBasedAccessControlInterceptor` checks role before allowing access
6. **@RequiredRole** - Annotation on endpoints specifies allowed roles
7. **Access Control** - Allows/denies based on role match

### Files Modified:
- ✅ `AuthController.java` - Added role parameter
- ✅ `AuthService.java` - Added role validation logic
- ✅ `ProductController.java` - Added @RequiredRole annotations
- ✅ `SupplierController.java` - Added @RequiredRole annotations
- ✅ `WebConfig.java` - Registered interceptor

### New Files Created:
- ✅ `UserRole.java` - Role enumeration
- ✅ `RequiredRole.java` - Role annotation
- ✅ `RoleBasedAccessControlInterceptor.java` - Role validation interceptor

---

## Testing Guide

### Test 1: Register Admin User
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"admin1","password":"Admin123","email":"admin@example.com","fullName":"Admin User","role":"ADMIN"}'
```

### Test 2: Register Manager User
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"manager1","password":"Manager123","email":"manager@example.com","fullName":"Manager User","role":"MANAGER"}'
```

### Test 3: Register Simple User
```bash
curl -X POST http://localhost:9000/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"user1","password":"User123","email":"user@example.com","fullName":"Simple User","role":"SIMPLE_USER"}'
```

### Test 4: Login and Get Token
```bash
curl -X POST http://localhost:9000/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin1","password":"Admin123"}'
```
Save the token from response

### Test 5: Test Access with Token
```bash
curl -X GET http://localhost:9000/api/products \
  -H "Authorization: Bearer <your-token>"
```

---

## Role Privileges Summary Table

| Operation | ADMIN | MANAGER | SIMPLE_USER |
|-----------|-------|---------|-------------|
| View Products | ✅ | ✅ | ✅ |
| Create Product | ✅ | ✅ | ❌ |
| Update Product | ✅ | ✅ | ❌ |
| Delete Product | ✅ | ✅ | ❌ |
| Delete All Products | ✅ | ❌ | ❌ |
| View Suppliers | ✅ | ✅ | ✅ |
| Create Supplier | ✅ | ✅ | ❌ |
| Update Supplier | ✅ | ✅ | ❌ |
| Delete Supplier | ✅ | ❌ | ❌ |

---

## Next Steps

To add role-based access to more controllers:

1. Add `@RequiredRole({"ADMIN", "MANAGER"})` to endpoints that should be restricted
2. Import: `import com.app.annotation.RequiredRole;`
3. Specify allowed roles in the annotation

Example:
```java
@PostMapping("/create")
@RequiredRole({"ADMIN", "MANAGER"})
public ResponseEntity<?> createResource() {
    // Only ADMIN and MANAGER can access
}
```

---

**✅ Role-Based Authorization System is now active and ready to use!**

