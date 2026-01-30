# Project Structure Overview

## Directory Layout

```
SugarfitAssignment/
├── src/
│   ├── main/
│   │   ├── java/com/sugarfit/service/
│   │   │   ├── ServiceStarterApplication.java      # Spring Boot entry point
│   │   │   ├── controller/
│   │   │   │   ├── HealthCheckController.java     # GET /api/health
│   │   │   │   └── DataProcessorController.java   # POST /api/example
│   │   │   ├── service/
│   │   │   │   └── DataProcessingService.java     # Business logic
│   │   │   ├── domain/
│   │   │   │   └── ProcessedData.java             # Domain entity
│   │   │   ├── dto/
│   │   │   │   ├── ProcessDataRequest.java        # Request DTO
│   │   │   │   ├── ProcessDataResponse.java       # Response DTO
│   │   │   │   └── ErrorResponse.java             # Error DTO
│   │   │   └── exception/
│   │   │       ├── ValidationException.java       # Custom exception
│   │   │       └── GlobalExceptionHandler.java    # Exception handler
│   │   └── resources/
│   │       ├── application.yml                     # Configuration
│   │       └── logback-spring.xml                 # Logging config
│   └── test/
│       └── java/com/sugarfit/service/
│           ├── controller/
│           │   └── DataProcessorControllerIntegrationTest.java
│           └── service/
│               └── DataProcessingServiceTest.java
├── pom.xml                              # Maven configuration
├── Dockerfile                           # Docker image definition
├── docker-compose.yml                   # Docker Compose config
├── .dockerignore                        # Docker build ignore
├── .gitignore                           # Git ignore rules
├── README.md                            # Full documentation
└── SETUP.md                             # Setup instructions (this file)
```

## File Descriptions

### Core Application Files

#### `ServiceStarterApplication.java`
The main Spring Boot application class. Entry point for the application.
- Bootstraps the Spring context
- Enables component scanning
- Runs the embedded Tomcat server

#### Controllers (`controller/`)

**HealthCheckController.java**
- Endpoint: `GET /api/health`
- Purpose: Application health status
- Response: JSON with status, version, timestamp
- Use case: Load balancer health checks, monitoring

**DataProcessorController.java**
- Endpoint: `POST /api/example`
- Purpose: Process incoming user data
- Request: `{"userId": "string", "value": number}`
- Response: `{"status": "SUCCESS", "requestId": "uuid"}`
- Error handling: Validates input, returns 400 for invalid data

#### Services (`service/`)

**DataProcessingService.java**
- Contains business logic for data processing
- Manages in-memory data store (CopyOnWriteArrayList for thread-safety)
- Methods:
  - `processData()` - Main processing logic
  - `getAllProcessedData()` - Retrieve stored data
  - `getProcessedDataCount()` - Get count of processed items

#### Domain Models (`domain/`)

**ProcessedData.java**
- Represents a processed data record
- Fields: id (UUID), userId, value, processedAt
- Factory method: `create()` for convenient instantiation

#### DTOs (`dto/`)

**ProcessDataRequest.java**
- Maps to incoming REST request body
- Fields: userId, value
- Uses Lombok for boilerplate reduction

**ProcessDataResponse.java**
- Maps to outgoing REST response body
- Fields: status, requestId
- Uses Lombok for boilerplate reduction

**ErrorResponse.java**
- Standard error response format
- Fields: error (type), message, timestamp, requestId
- Used by global exception handler

#### Exception Handling (`exception/`)

**ValidationException.java**
- Custom runtime exception for validation errors
- Thrown by controllers and services
- Caught and handled by GlobalExceptionHandler

**GlobalExceptionHandler.java**
- Centralized REST exception handling (@RestControllerAdvice)
- Catches all exceptions from all endpoints
- Returns consistent error response format
- Logs errors for debugging
- Provides user-friendly messages

### Configuration Files

#### `application.yml`
Spring Boot configuration file:
- Server port: 8080
- Application name: service-starter-template
- Logging configuration
- Actuator endpoints
- Profile-specific settings (dev/prod)

#### `logback-spring.xml`
Logging configuration:
- Console appender for development (human-readable)
- File appender for persistence
- JSON appender for production (ELK/CloudWatch)
- Profile-aware configuration (dev shows DEBUG, prod shows INFO)
- Rolling file policy (max 10MB, 10 day history)

### Testing Files

#### `DataProcessorControllerIntegrationTest.java`
Integration tests for the data processor endpoint:
- Tests successful data processing (201 Created)
- Tests validation error handling (400 Bad Request)
- Tests missing required fields
- Uses `@SpringBootTest` and `MockMvc`

#### `DataProcessingServiceTest.java`
Unit tests for business logic:
- Tests data processing and UUID generation
- Tests data storage and retrieval
- Tests data count tracking
- Tests isolation from Spring context

### Build & Deployment

#### `pom.xml`
Maven build configuration:
- Defines project metadata
- Dependencies (Spring Boot, Lombok, Logstash, etc.)
- Build plugins (spring-boot-maven-plugin)
- Java version: 17
- Spring Boot version: 3.3.0

#### `Dockerfile`
Multi-stage Docker build:
- **Stage 1 (Builder)**: Maven build environment
  - Uses `maven:3.9.6-eclipse-temurin-17-alpine`
  - Compiles the application
  - Creates JAR file
- **Stage 2 (Runtime)**: Minimal runtime image
  - Uses `eclipse-temurin:17-jre-alpine`
  - Only includes JRE (not JDK)
  - Smaller image size (~200MB vs ~800MB)
  - Health check configured
  - Exposes port 8080

#### `docker-compose.yml`
Docker Compose orchestration:
- Builds and runs the service container
- Maps port 8080
- Mounts logs volume
- Configures health checks
- Sets environment variables

#### `.dockerignore`
Files excluded from Docker build context

#### `.gitignore`
Files excluded from Git version control

### Documentation

#### `README.md`
Comprehensive project documentation:
- Quick start guide
- Architecture explanation
- API documentation
- Design decisions
- Assumptions and trade-offs
- Future roadmap
- Contributing guidelines

#### `SETUP.md`
Setup and getting started guide:
- Installation instructions (macOS, Linux, Windows)
- Building the project
- Running the service
- Testing endpoints
- IDE setup (IntelliJ, VS Code, Eclipse)
- Troubleshooting common issues

## Architecture Overview

### Layer Separation

```
┌─────────────────────────────────┐
│  HTTP Layer (REST Endpoints)    │
│  - Controllers                  │
│  - Request/Response DTOs        │
│  - Exception Handlers           │
└────────────────┬────────────────┘
                 │
┌────────────────▼────────────────┐
│  Business Logic Layer           │
│  - Services                     │
│  - Validation                   │
│  - Data Processing              │
└────────────────┬────────────────┘
                 │
┌────────────────▼────────────────┐
│  Domain Layer                   │
│  - Domain Entities              │
│  - Business Rules               │
│  - Value Objects                │
└─────────────────────────────────┘
```

### Request Flow

```
1. Client sends HTTP request
   ↓
2. Controller receives request
   ↓
3. Controller validates input
   ↓
4. Controller calls Service
   ↓
5. Service executes business logic
   ↓
6. Service returns Domain object
   ↓
7. Controller builds Response DTO
   ↓
8. Controller returns HTTP response
   ↓
9. Client receives response
```

### Error Flow

```
1. Client sends invalid request
   ↓
2. Controller validation fails
   ↓
3. ValidationException thrown
   ↓
4. GlobalExceptionHandler catches it
   ↓
5. Handler logs error with requestId
   ↓
6. Handler builds ErrorResponse
   ↓
7. Handler returns 400 Bad Request
   ↓
8. Client receives error with details
```

## Key Design Patterns

### 1. Layered Architecture
- Clear separation of concerns
- Each layer has single responsibility
- Easy to test in isolation

### 2. Dependency Injection
- Spring manages object creation
- Loose coupling between components
- Easy to mock in tests

### 3. Exception Translation
- Domain exceptions become HTTP responses
- Centralized in GlobalExceptionHandler
- Consistent error format

### 4. DTO Pattern
- HTTP data separate from domain model
- Request/Response mapping in controller
- Protects internal domain model

### 5. Service Pattern
- Business logic in service layer
- Reusable across multiple controllers
- Testable in isolation

## Technology Stack

| Category | Technology | Version | Purpose |
|----------|-----------|---------|---------|
| Framework | Spring Boot | 3.3.0 | Application framework |
| Language | Java | 17 | Programming language |
| Build | Maven | 3.8.0+ | Project build tool |
| Testing | JUnit 5 | (via Spring Boot) | Unit testing |
| Mocking | Mockito | (via Spring Boot) | Test mocking |
| Serialization | Jackson | (via Spring Boot) | JSON mapping |
| Logging | SLF4J + Logback | (via Spring Boot) | Logging facade |
| Structured Logging | Logstash Logback | 7.4 | JSON logging |
| Utilities | Lombok | (via Spring Boot) | Boilerplate reduction |
| Containerization | Docker | Latest | Container image |
| Orchestration | Docker Compose | Latest | Container orchestration |

## Configuration Profiles

### Development Profile (default)
- Debug logging enabled
- Console output (readable format)
- Health check shows all details
- Actuator endpoints exposed

### Production Profile
- Info logging only
- File output (plain text)
- JSON logging to separate file
- Limited health check details
- Optimized for production monitoring

Switch profiles:
```bash
-Dspring.profiles.active=prod
```

## Extension Points

### Adding New Endpoints
1. Create controller method
2. Define request DTO
3. Define response DTO
4. Implement service method
5. Add exception handling

### Adding New Business Logic
1. Add method to service
2. Add domain logic if needed
3. Add tests
4. Document behavior

### Adding New Validations
1. Add validation in controller
2. Throw ValidationException
3. Exception handler catches it
4. Client receives 400 error

### Adding Database Persistence
1. Add Spring Data JPA dependency
2. Create @Entity classes
3. Create Repository interface
4. Inject repository in service
5. Replace in-memory storage

---

**See README.md for detailed design decisions and roadmap.**
