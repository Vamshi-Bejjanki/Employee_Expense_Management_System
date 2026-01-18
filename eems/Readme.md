# Employee Expense Management System (EEMS)

## Overview
A role-based expense management system built with Spring Boot that handles the complete lifecycle of employee expense submissions, approvals, and payments.

## System Roles
1. **Admin** - System and user management
2. **Employee** - Expense submission and tracking
3. **Manager** - Expense validation and approval
4. **Finance** - Payment processing

## Technology Stack
- **Backend**: Java 17, Spring Boot 3.2.1
- **Database**: MySQL 8.0
- **Security**: Spring Security + JWT
- **Build Tool**: Maven
- **Architecture**: Layered (Controller → Service → Repository)

## Project Structure
```
com.company.eems
 ├── config         - Security, JWT, and application configurations
 ├── controller     - REST API endpoints
 ├── service        - Business logic layer
 ├── repository     - Data access layer
 ├── entity         - JPA entities (database tables)
 ├── dto            - Request/Response objects
 └── exception      - Custom exceptions and handlers
```

## Prerequisites
- Java 17 or higher
- Maven 3.6+
- MySQL 8.0+
- Git

## Setup Instructions

### 1. Clone the Repository
```bash
git clone <repository-url>
cd eems
```

### 2. Database Setup
Create MySQL database:
```sql
CREATE DATABASE eems_db;
```

### 3. Configure Database
Update `src/main/resources/application.properties`:
```properties
spring.datasource.username=your_mysql_username
spring.datasource.password=your_mysql_password
```

### 4. Build the Project
```bash
mvn clean install
```

### 5. Run the Application
```bash
mvn spring-boot:run
```

Application will start on `http://localhost:8080`

## Database Configuration
The application uses MySQL with the following default settings:
- **Database Name**: eems_db
- **Port**: 3306
- **Auto-create**: Enabled
- **DDL Strategy**: update (creates/updates tables automatically)

## File Upload Configuration
- **Max File Size**: 10MB
- **Upload Directory**: ./uploads
- **Supported Formats**: Images and documents for expense proofs

## Security
- JWT-based authentication
- Role-based access control (RBAC)
- Token expiration: 24 hours

## API Endpoints (To be documented as modules are built)
Base URL: `http://localhost:8080/api`

## Development Guidelines
1. All new files must fit into the defined package structure
2. Follow naming conventions:
   - Entities: `User.java`, `Expense.java`
   - Repositories: `UserRepository.java`
   - Services: `UserService.java`
   - Controllers: `UserController.java`
3. Use Lombok annotations to reduce boilerplate
4. Always validate inputs using `@Valid` and validation annotations
5. Handle exceptions using global exception handler

## Build Status
✅ Foundation setup complete
⏳ Modules in progress

## Contributing
This project follows a modular development approach. Each feature is built as a separate piece that integrates into the base structure.

## License
vamshi 

## Contact
