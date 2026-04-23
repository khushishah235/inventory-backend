# Role-Based Authorization System - Visual Guide

## System Architecture

```
┌─────────────────────────────────────────────────────────────────────┐
│                         CLIENT (Frontend)                            │
│  Sends: POST /api/auth/register with role                           │
│         or POST /api/auth/login                                     │
└────────────────────────┬────────────────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────────────────┐
│                      API LAYER (Backend)                             │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │ AuthController                                               │  │
│  │  - register() ← accepts role parameter                      │  │
│  │  - login()   ← returns token with role                      │  │
│  └──────────────────────────────────────────────────────────────┘  │
└────────────────────────┬────────────────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────────────────┐
│                    SERVICE LAYER                                     │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │ AuthService                                                  │  │
│  │  - register(username, password, email, fullName, role)      │  │
│  │    ├─ validateAndAssignRole(role)                           │  │
│  │    ├─ Check: ADMIN, MANAGER, SIMPLE_USER                    │  │
│  │    └─ Default: SIMPLE_USER if invalid/null                  │  │
│  │  - login(username, password)                                │  │
│  │    └─ Return: token + user with role                        │  │
│  └──────────────────────────────────────────────────────────────┘  │
└────────────────────────┬────────────────────────────────────────────┘
                         │
                         ↓
┌─────────────────────────────────────────────────────────────────────┐
│                    DATABASE LAYER                                    │
│  ┌──────────────────────────────────────────────────────────────┐  │
│  │ User Table                                                   │  │
│  │  id | username | password | email | fullName | role         │  │
│  │  1  | admin1   | $hash    | ...   | Admin    | ADMIN         │  │
│  │  2  | manager1 | $hash    | ...   | Manager  | MANAGER       │  │
│  │  3  | user1    | $hash    | ...   | User     | SIMPLE_USER   │  │
│  └──────────────────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────────────────┘
```

---

## API Request Flow with Role Check

```
┌──────────────────────────────────────────────────────────────────┐
│  1. CLIENT REQUEST                                               │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │ POST /api/products                                         │ │
│  │ Authorization: Bearer <token>                             │ │
│  │ Content-Type: application/json                            │ │
│  │ {name: "Laptop", sku: "LAP-001", ...}                     │ │
│  └────────────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────────┘
                              ↓
┌──────────────────────────────────────────────────────────────────┐
│  2. RoleBasedAccessControlInterceptor                            │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │ preHandle()                                                │ │
│  │ ├─ Extract token from "Authorization: Bearer" header      │ │
│  │ ├─ Call authService.validateToken(token)                  │ │
│  │ │   └─ Returns: User object with role                     │ │
│  │ ├─ Read @RequiredRole annotation from endpoint            │ │
│  │ │   └─ For POST /api/products: ["ADMIN", "MANAGER"]       │ │
│  │ ├─ Check if user.role matches required roles             │ │
│  │ │   └─ user.role = "SIMPLE_USER"                          │ │
│  │ │   └─ Required = ["ADMIN", "MANAGER"]                    │ │
│  │ │   └─ NO MATCH!                                          │ │
│  │ └─ Return 403 Forbidden                                    │ │
│  └────────────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────────┘
                              ↓
┌──────────────────────────────────────────────────────────────────┐
│  3. RESPONSE                                                     │
│  ┌────────────────────────────────────────────────────────────┐ │
│  │ HTTP/1.1 403 Forbidden                                     │ │
│  │ Content-Type: application/json                            │ │
│  │ {                                                          │ │
│  │   "error": "Access denied. Required roles: [ADMIN, MANAGER]"
│  │ }                                                          │ │
│  └────────────────────────────────────────────────────────────┘ │
└──────────────────────────────────────────────────────────────────┘
```

---

## Role Decision Tree

```
                    USER REQUESTS /api/products
                           ↓
                ┌──────────────────────────┐
                │  Has Authorization       │
                │  Bearer Token?           │
                └─────┬──────────┬─────────┘
                      NO         YES
                      ↓          ↓
                   401  ┌────────────────────┐
                      │  Get user from      │
                      │  token's session    │
                      └─────┬──────────┬────┘
                           NO        YES
                           ↓         ↓
                        401  ┌──────────────────────────┐
                            │ Check @RequiredRole      │
                            │ on endpoint              │
                            └─────┬──────────┬─────────┘
                                  │          │
                         ┌────────┴──┬───────┴────────┐
                         ↓           ↓                ↓
                    @RequiredRole    Can continue?
                    {"ADMIN"}                      YES
                         ↓                        ↓
                ┌─────────────────┐            ┌─────────────────┐
                │ Is user role    │            │ EXECUTE         │
                │ in required     │            │ ENDPOINT        │
                │ list?           │            │                 │
                └──┬──────┬───────┘            └────────┬────────┘
                   NO    YES                           ↓
                   ↓      ↓                         200 OK
                  403    200                        Response
                        OK
```

---

## Three Role Types

```
┌─────────────────────────────────────────────────────────────────┐
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  🔓 ADMIN                                                │  │
│  │     Permissions: Full Access                            │  │
│  │     Can: Create, Read, Update, Delete ALL               │  │
│  │     Special: Can delete all resources at once           │  │
│  │     Use Case: System administrator                      │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  🔒 MANAGER                                              │  │
│  │     Permissions: Manage Access                          │  │
│  │     Can: Create, Read, Update, Delete individual items  │  │
│  │     Cannot: Delete all at once, Delete suppliers        │  │
│  │     Use Case: Business manager, team lead               │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                  │
│  ┌──────────────────────────────────────────────────────────┐  │
│  │  🔐 SIMPLE_USER                                          │  │
│  │     Permissions: Read-Only Access                       │  │
│  │     Can: View resources                                 │  │
│  │     Cannot: Create, Update, Delete anything             │  │
│  │     Use Case: Customer, viewer, read-only user          │  │
│  └──────────────────────────────────────────────────────────┘  │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

---

## Registration Process with Role

```
CLIENT                          AUTHCONTROLLER              AUTHSERVICE
  │                                   │                          │
  ├─ POST /api/auth/register         │                          │
  │  with role="ADMIN"               │                          │
  ├──────────────────────────────────→│                          │
  │                                   ├─ register(...)            │
  │                                   │ with role="ADMIN"        │
  │                                   ├─────────────────────────→ │
  │                                   │                          │
  │                                   │  validateAndAssignRole() │
  │                                   │  ├─ Check: is "ADMIN"?   │
  │                                   │  ├─ YES! Valid role      │
  │                                   │  └─ Return "ADMIN"       │
  │                                   │                    ┌─────┤
  │                                   │  Save to DB:       │     │
  │                                   │  User {            │     │
  │                                   │    role: "ADMIN"   │     │
  │                                   │  }                 │     │
  │                                   │                    │     │
  │                                   │ ← ← ← ← ← ← ← ← ← ← ←   │
  │                                   │ {message, user}           │
  │ ← ← ← ← ← ← ← ← ← ← ← ← ← ← ← ← ←│ with role: "ADMIN"       │
  │                                   │                          │
  ✓ User created with role!
```

---

## Login and Token Flow

```
CLIENT                  AUTHCONTROLLER           AUTHSERVICE
  │                           │                      │
  ├─ POST /api/auth/login     │                      │
  │  {username, password}     │                      │
  ├────────────────────────────→│                     │
  │                            ├─ login()            │
  │                            ├──────────────────────→
  │                            │                     │
  │                            │  Find user by       │
  │                            │  username           │
  │                            │  ├─ User found      │
  │                            │  │  role: "ADMIN"   │
  │                            │  ├─ Check password  │
  │                            │  │  ✓ Matches       │
  │                            │  │                  │
  │                            │  ├─ Create token:   │
  │                            │  │  UUID.random()   │
  │                            │  │                  │
  │                            │  ├─ Store session:  │
  │                            │  │  {token → User}  │
  │                            │                     │
  │                            │ ← ← ← ← ← ← ← ← ← ←
  │                            │ {token, user}       │
  │ ← ← ← ← ← ← ← ← ← ← ← ← ← ←│ with role: "ADMIN"  │
  │                            │                    │
  ├─ Save token
  ├─ Use in future requests:
  │  Authorization: Bearer <token>
```

---

## Endpoint Authorization Matrix

```
ENDPOINT                          GET    POST   PUT    DELETE DELETE ALL

Products:
/api/products                      ✓      ✓      ✓      ✓      ✓
/api/products/{id}                 ✓      -      ✓      ✓      -
/api/products/clear-all            -      -      -      -      ✓

Suppliers:
/api/suppliers/all-supplier        ✓      ✓      ✓      ✓      -
/api/suppliers/{id}                ✓      -      ✓      ✓      -

Legend:
✓ = Allowed for all roles
(Only applies to roles that have access)

┌─────────────────────────────────────────────────────────┐
│ ROLE          │ POST  │ PUT  │ DELETE │ DELETE ALL      │
├─────────────────────────────────────────────────────────┤
│ ADMIN         │ ✅    │ ✅   │ ✅     │ ✅              │
│ MANAGER       │ ✅    │ ✅   │ ✅*    │ ❌              │
│ SIMPLE_USER   │ ❌    │ ❌   │ ❌     │ ❌              │
└─────────────────────────────────────────────────────────┘

* MANAGER can delete individual items but not all suppliers
```

---

## Key Components

```
┌──────────────────────────────────────────────────────────┐
│                                                          │
│  UserRole.java                                          │
│  ├─ ADMIN: "Full administrative access"                │
│  ├─ MANAGER: "Can manage resources"                    │
│  └─ SIMPLE_USER: "Limited access - read only"          │
│                                                          │
├──────────────────────────────────────────────────────────┤
│                                                          │
│  RequiredRole.java (@interface)                         │
│  └─ Annotation to mark endpoints with required roles    │
│                                                          │
├──────────────────────────────────────────────────────────┤
│                                                          │
│  RoleBasedAccessControlInterceptor.java                 │
│  ├─ Intercepts all API requests                         │
│  ├─ Extracts token from Authorization header           │
│  ├─ Gets user from token                                │
│  ├─ Checks @RequiredRole annotation                     │
│  ├─ Compares user role with required roles             │
│  └─ Allows or denies access                             │
│                                                          │
├──────────────────────────────────────────────────────────┤
│                                                          │
│  AuthService.java                                       │
│  ├─ register() with role parameter                     │
│  ├─ validateAndAssignRole()                            │
│  └─ login() returns token with role                     │
│                                                          │
└──────────────────────────────────────────────────────────┘
```

---

**Visual representation of the complete role-based authorization system!** 🎨

