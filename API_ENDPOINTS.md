# 📋 API Endpoints Reference

## Base URL
```
http://localhost:8080
```

## Authentication Endpoints

### 1. Signup
```http
POST /auth/signup
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@example.com",
  "password": "password123",
  "role": "USER"
}
```

**Response:**
```json
{
  "success": true,
  "message": "User registered successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "email": "john@example.com",
    "role": "USER",
    "message": "User registered successfully"
  },
  "timestamp": "2025-01-01T10:00:00"
}
```

### 2. Login
```http
POST /auth/login
Content-Type: application/json

{
  "email": "john@example.com",
  "password": "password123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "email": "john@example.com",
    "role": "USER",
    "message": "Login successful"
  },
  "timestamp": "2025-01-01T10:00:00"
}
```

---

## User Management Endpoints (Admin Only)

### 3. Create User
```http
POST /users
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Jane Doe",
  "email": "jane@example.com",
  "password": "password123",
  "role": "LIBRARIAN",
  "status": "ACTIVE"
}
```

### 4. Get User by ID
```http
GET /users/{id}
Authorization: Bearer <token>
```

### 5. Get User by Email
```http
GET /users/email/{email}
Authorization: Bearer <token>
```

### 6. Get All Users (Paginated)
```http
GET /users?page=0&size=10&sortBy=id&sortDir=ASC
Authorization: Bearer <token>
```

### 7. Update User
```http
PUT /users/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Jane Doe Updated",
  "email": "jane@example.com",
  "password": "newpassword123",
  "role": "LIBRARIAN",
  "status": "ACTIVE"
}
```

### 8. Delete User
```http
DELETE /users/{id}
Authorization: Bearer <token>
```

---

## Library Management Endpoints (Admin Only)

### 9. Create Library
```http
POST /libraries
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Central Library",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "phone": "1234567890",
  "email": "central@library.com",
  "description": "Main branch library"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Library created successfully",
  "data": {
    "id": 1,
    "name": "Central Library",
    "address": "123 Main St",
    "city": "New York",
    "state": "NY",
    "zipCode": "10001",
    "phone": "1234567890",
    "email": "central@library.com",
    "description": "Main branch library",
    "totalBooks": 0,
    "createdAt": "2025-01-01T10:00:00",
    "updatedAt": "2025-01-01T10:00:00"
  },
  "timestamp": "2025-01-01T10:00:00"
}
```

### 10. Get Library by ID
```http
GET /libraries/{id}
Authorization: Bearer <token>
```

### 11. Get All Libraries (Paginated)
```http
GET /libraries?page=0&size=10&sortBy=id&sortDir=ASC
Authorization: Bearer <token>
```

### 12. Get All Libraries (List)
```http
GET /libraries/all
Authorization: Bearer <token>
```

### 13. Update Library
```http
PUT /libraries/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Central Library Updated",
  "address": "123 Main St",
  "city": "New York",
  "state": "NY",
  "zipCode": "10001",
  "phone": "1234567890",
  "email": "central@library.com",
  "description": "Updated description"
}
```

### 14. Delete Library
```http
DELETE /libraries/{id}
Authorization: Bearer <token>
```

**Note:** Cannot delete a library if it has books. Remove all books first.

---

## Book Management Endpoints

### 15. Add Book (Admin/Librarian)
```http
POST /books
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Spring Boot in Action",
  "author": "Craig Walls",
  "category": "Technology",
  "isbn": "978-1617292545",
  "totalCopies": 10,
  "libraryId": 1
}
```

**Note:** `libraryId` is required. Book must belong to a library.

### 16. Get Book by ID
```http
GET /books/{id}
Authorization: Bearer <token>
```

**Response:**
```json
{
  "success": true,
  "message": "Book retrieved successfully",
  "data": {
    "id": 1,
    "title": "Spring Boot in Action",
    "author": "Craig Walls",
    "category": "Technology",
    "isbn": "978-1617292545",
    "libraryId": 1,
    "libraryName": "Central Library",
    "totalCopies": 10,
    "availableCopies": 8,
    "createdAt": "2025-01-01T10:00:00",
    "updatedAt": "2025-01-01T10:00:00"
  },
  "timestamp": "2025-01-01T10:00:00"
}
```

### 17. Get All Books (Paginated)
```http
GET /books?page=0&size=10&sortBy=id&sortDir=ASC
Authorization: Bearer <token>
```

### 18. Search Books
```http
GET /books/search?keyword=spring
Authorization: Bearer <token>
```

### 19. Get Books by Category
```http
GET /books/category/{category}
Authorization: Bearer <token>
```

### 20. Get Books by Library
```http
GET /books/library/{libraryId}
Authorization: Bearer <token>
```

### 21. Update Book (Admin/Librarian)
```http
PUT /books/{id}
Authorization: Bearer <token>
Content-Type: application/json

{
  "title": "Spring Boot in Action - Updated",
  "author": "Craig Walls",
  "category": "Technology",
  "isbn": "978-1617292545",
  "totalCopies": 15,
  "libraryId": 1
}
```

**Note:** `libraryId` is required when updating a book.

### 22. Delete Book (Admin/Librarian)
```http
DELETE /books/{id}
Authorization: Bearer <token>
```

---

## Library Transaction Endpoints (Admin/Librarian)

### 23. Issue Book
```http
POST /library/issue
Authorization: Bearer <token>
Content-Type: application/json

{
  "userId": 1,
  "bookId": 1,
  "daysToReturn": 14
}
```

### 24. Return Book
```http
POST /library/return/{transactionId}
Authorization: Bearer <token>
```

### 25. Get Transaction by ID
```http
GET /library/transactions/{id}
Authorization: Bearer <token>
```

### 26. Get Transactions by User
```http
GET /library/transactions/user/{userId}
Authorization: Bearer <token>
```

### 27. Get Transactions by Book
```http
GET /library/transactions/book/{bookId}
Authorization: Bearer <token>
```

### 28. Get All Transactions (Paginated)
```http
GET /library/transactions?page=0&size=10&sortBy=id&sortDir=DESC
Authorization: Bearer <token>
```

### 29. Get Overdue Transactions
```http
GET /library/transactions/overdue
Authorization: Bearer <token>
```

---

## Response Format

All responses follow this structure:

### Success Response
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": "2025-01-01T10:00:00"
}
```

### Error Response
```json
{
  "success": false,
  "message": "Error message",
  "data": null,
  "timestamp": "2025-01-01T10:00:00"
}
```

### Validation Error Response
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "email": "Email should be valid",
    "password": "Password must be at least 6 characters"
  },
  "timestamp": "2025-01-01T10:00:00"
}
```

---

## HTTP Status Codes

- `200 OK` - Request successful
- `201 Created` - Resource created successfully
- `400 Bad Request` - Invalid request data
- `401 Unauthorized` - Authentication required
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server error

---

## Role-Based Access

| Endpoint | ADMIN | LIBRARIAN | USER |
|----------|-------|-----------|------|
| `/auth/**` | ✅ | ✅ | ✅ |
| `/users/**` | ✅ | ❌ | ❌ |
| `/libraries` (GET) | ✅ | ✅ | ✅ |
| `/libraries` (POST/PUT/DELETE) | ✅ | ❌ | ❌ |
| `/books` (GET) | ✅ | ✅ | ✅ |
| `/books` (POST/PUT/DELETE) | ✅ | ✅ | ❌ |
| `/library/**` | ✅ | ✅ | ❌ |

---

## Notes

1. All protected endpoints require JWT token in Authorization header
2. Token format: `Authorization: Bearer <your_jwt_token>`
3. JWT tokens expire after 24 hours (configurable)
4. Pagination defaults: page=0, size=10
5. Sorting: Use `sortBy` and `sortDir` (ASC/DESC) parameters
6. **Library Management**: Only ADMIN can create, update, or delete libraries
7. **Book Management**: Books must belong to a library. `libraryId` is required when creating or updating books
8. **Library Deletion**: Cannot delete a library if it has books. Remove all books first
