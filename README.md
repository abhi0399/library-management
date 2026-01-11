# 📚 Library Management System

A comprehensive monolithic Library Management System built with Spring Boot, featuring JWT authentication, role-based access control, Redis caching, and MongoDB audit logging.

## 🏗️ Architecture

This application follows a **layered architecture** pattern:
- **Controller Layer**: REST API endpoints
- **Service Layer**: Business logic
- **Repository Layer**: Data access
- **Entity Layer**: Domain models

## 🛠️ Technology Stack

- **Java**: 17
- **Framework**: Spring Boot 4.0.1
- **Security**: Spring Security + JWT
- **Database**: 
  - MySQL (Main application data)
  - MongoDB (Audit logs)
- **Caching**: Redis
- **Messaging**: Redis Pub/Sub
- **ORM**: Spring Data JPA
- **Build Tool**: Maven
- **API Documentation**: Swagger/OpenAPI 3
- **Validation**: Jakarta Validation

## 📋 Prerequisites

Before running the application, ensure you have:

1. **Java 17** installed
2. **MySQL** server running (default port 3306)
3. **MongoDB** server running (default port 27017)
4. **Redis** server running (default port 6379)
5. **Maven** installed (or use Maven wrapper)

## 🚀 Setup Instructions

### 1. Database Setup

#### MySQL
```sql
CREATE DATABASE library_management;
```

Update `application.properties` with your MySQL credentials:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

#### MongoDB
MongoDB will automatically create the `library_audit` database when the application starts.

#### Redis
Ensure Redis is running on localhost:6379 (default configuration).

### 2. Build the Project

```bash
mvn clean install
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

Or using the Maven wrapper:
```bash
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## 📖 API Documentation

Once the application is running, access Swagger UI at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs

## 🔐 Authentication & Authorization

### User Roles

1. **ADMIN**: Full access to all operations
2. **LIBRARIAN**: Can manage books and transactions
3. **USER**: Can view books and their own transactions

### Authentication Flow

1. **Signup**: `POST /auth/signup`
   ```json
   {
     "name": "John Doe",
     "email": "john@example.com",
     "password": "password123",
     "role": "USER"
   }
   ```

2. **Login**: `POST /auth/login`
   ```json
   {
     "email": "john@example.com",
     "password": "password123"
   }
   ```

3. **Use Token**: Include the JWT token in the Authorization header:
   ```
   Authorization: Bearer <your_jwt_token>
   ```

## 📝 API Endpoints

### Authentication
- `POST /auth/signup` - Register a new user
- `POST /auth/login` - Login and get JWT token

### User Management (Admin only)
- `POST /users` - Create user
- `GET /users/{id}` - Get user by ID
- `GET /users/email/{email}` - Get user by email
- `GET /users` - Get all users (paginated)
- `PUT /users/{id}` - Update user
- `DELETE /users/{id}` - Delete user

### Library Management (Admin only)
- `POST /libraries` - Create library
- `GET /libraries/{id}` - Get library by ID
- `GET /libraries` - Get all libraries (paginated)
- `GET /libraries/all` - Get all libraries (list)
- `PUT /libraries/{id}` - Update library
- `DELETE /libraries/{id}` - Delete library

### Book Management
- `POST /books` - Add book (Admin/Librarian) - **Requires libraryId**
- `GET /books/{id}` - Get book by ID
- `GET /books` - Get all books (paginated)
- `GET /books/search?keyword=java` - Search books
- `GET /books/category/{category}` - Get books by category
- `GET /books/library/{libraryId}` - Get books by library
- `PUT /books/{id}` - Update book (Admin/Librarian) - **Requires libraryId**
- `DELETE /books/{id}` - Delete book (Admin/Librarian)

### Library Transactions
- `POST /library/issue` - Issue book to user (Admin/Librarian)
- `POST /library/return/{transactionId}` - Return book (Admin/Librarian)
- `GET /library/transactions/{id}` - Get transaction by ID
- `GET /library/transactions/user/{userId}` - Get user's transactions
- `GET /library/transactions/book/{bookId}` - Get book's transactions
- `GET /library/transactions` - Get all transactions (paginated)
- `GET /library/transactions/overdue` - Get overdue transactions

## 🎯 Features

### ✅ Implemented Features

1. **JWT Authentication & Authorization**
   - Secure token-based authentication
   - Role-based access control (RBAC)
   - Token expiration handling

2. **User Management**
   - CRUD operations for users
   - Role assignment
   - User status management

3. **Library Management**
   - Create, update, delete libraries (Admin only)
   - View all libraries
   - Library information management
   - Books belong to specific libraries

4. **Book Management**
   - Add, update, delete books (must belong to a library)
   - Search functionality (title, author, category)
   - Availability tracking
   - Category filtering
   - Filter books by library

5. **Library Transactions**
   - Issue books to users
   - Return books
   - Track due dates
   - Overdue detection
   - Prevent duplicate issues

6. **Redis Caching**
   - Cache book search results
   - Cache frequently accessed book details
   - Cache user data
   - Cache library information
   - Automatic cache eviction

7. **Audit Logging**
   - All important actions are logged
   - Redis Pub/Sub for real-time notifications
   - MongoDB persistence for audit logs
   - Action tracking (CREATE, UPDATE, DELETE, ISSUE, RETURN, LIBRARY operations)

8. **Global Exception Handling**
   - Centralized error handling
   - Proper HTTP status codes
   - Validation error messages

9. **API Documentation**
   - Swagger/OpenAPI 3 integration
   - Interactive API testing
   - JWT authentication support in Swagger

## 📁 Project Structure

```
src/main/java/com/library/management/
├── controller/
│   ├── AuthController.java
│   ├── UserController.java
│   ├── BookController.java
│   ├── LibraryController.java
│   └── LibraryManagementController.java
├── service/
│   ├── AuthService.java
│   ├── UserService.java
│   ├── BookService.java
│   ├── LibraryService.java
│   ├── LibraryManagementService.java
│   └── AuditService.java
├── repository/
│   ├── UserRepository.java
│   ├── BookRepository.java
│   ├── LibraryRepository.java
│   ├── LibraryTransactionRepository.java
│   └── AuditLogRepository.java
├── entity/
│   ├── User.java
│   ├── Book.java
│   ├── Library.java
│   ├── LibraryTransaction.java
│   └── AuditLog.java
├── dto/
│   ├── request/
│   │   ├── SignupRequest.java
│   │   ├── LoginRequest.java
│   │   ├── BookRequest.java
│   │   ├── UserRequest.java
│   │   ├── LibraryRequest.java
│   │   └── IssueBookRequest.java
│   └── response/
│       ├── AuthResponse.java
│       ├── UserResponse.java
│       ├── BookResponse.java
│       ├── LibraryResponse.java
│       ├── LibraryTransactionResponse.java
│       └── ApiResponse.java
├── security/
│   ├── JwtUtil.java
│   ├── JwtFilter.java
│   ├── CustomUserDetailsService.java
│   └── SecurityConfig.java
├── config/
│   ├── RedisConfig.java
│   ├── MongoConfig.java
│   └── SwaggerConfig.java
├── exception/
│   └── GlobalExceptionHandler.java
└── LibraryManagementApplication.java
```

## 🔧 Configuration

### JWT Configuration
Update `application.properties`:
```properties
jwt.secret=your-secret-key-must-be-at-least-256-bits
jwt.expiration=86400000  # 24 hours in milliseconds
```

### Database Configuration
Update connection strings in `application.properties` as needed.

## 🧪 Testing

### Using Postman

1. Import the API collection (create manually based on endpoints)
2. Start with `/auth/signup` to create a user
3. Use `/auth/login` to get JWT token
4. Copy the token and use it in Authorization header for protected endpoints

### Sample Test Flow

1. **Create Admin User**:
   ```bash
   POST /auth/signup
   {
     "name": "Admin User",
     "email": "admin@library.com",
     "password": "admin123",
     "role": "ADMIN"
   }
   ```

2. **Login**:
   ```bash
   POST /auth/login
   {
     "email": "admin@library.com",
     "password": "admin123"
   }
   ```

3. **Create Library** (Admin only):
   ```bash
   POST /libraries
   Authorization: Bearer <token>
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

4. **Add Book** (with JWT token and libraryId):
   ```bash
   POST /books
   Authorization: Bearer <token>
   {
     "title": "Spring Boot in Action",
     "author": "Craig Walls",
     "category": "Technology",
     "isbn": "978-1617292545",
     "totalCopies": 10,
     "libraryId": 1
   }
   ```

## 📊 Audit Logging

All important actions are automatically logged:
- User creation, update, deletion
- Library creation, update, deletion
- Book addition, update, deletion
- Book issue and return operations

Audit logs are:
1. Published to Redis Pub/Sub channel (`audit_channel`)
2. Persisted in MongoDB (`library_audit.audit_logs` collection)

## 🚨 Important Notes

1. **JWT Secret**: Change the default JWT secret in production
2. **Database Credentials**: Update MySQL credentials in `application.properties`
3. **Redis/MongoDB**: Ensure both services are running before starting the application
4. **First User**: Create an ADMIN user via signup to manage the system
5. **Library Setup**: Create at least one library before adding books (books must belong to a library)

## 🐛 Troubleshooting

### Common Issues

1. **Connection refused to MySQL/MongoDB/Redis**
   - Ensure all services are running
   - Check connection strings in `application.properties`

2. **JWT token invalid**
   - Check token expiration
   - Ensure token is included in Authorization header with "Bearer " prefix

3. **Access Denied**
   - Verify user role has required permissions
   - Check `@PreAuthorize` annotations on endpoints

## 📄 License

This project is for educational purposes.

## 👨‍💻 Development

Built with ❤️ using Spring Boot following best practices:
- Clean code principles
- SOLID principles
- Layered architecture
- Separation of concerns
- Proper error handling
- Comprehensive logging

---

**Happy Coding! 🚀**
