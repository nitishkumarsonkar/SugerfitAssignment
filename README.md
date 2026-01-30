# Service Starter Template

A production-ready Spring Boot microservice template designed to serve as the foundation for building high-quality backend services. This template embodies best practices in software architecture, operational readiness, and code quality.

## Table of Contents

- [Quick Start](#quick-start)
- [Architecture](#architecture)
- [API Documentation](#api-documentation)
- [Running the Service](#running-the-service)
- [Design Decisions](#design-decisions)
- [Assumptions & Trade-offs](#assumptions--trade-offs)
- [Future Roadmap](#future-roadmap)
- [Contributing](#contributing)

---

## Quick Start

### Prerequisites

- **Java 17+** (OpenJDK or Oracle JDK)
- **Maven 3.8.0+**
- **Docker** (optional, for containerized deployment)
- **Git**

### 1. Clone & Build

```bash
git clone https://github.com/nitishkumarsonkar/SugerfitAssignment
cd SugarfitAssignment

# Build the project
mvn clean package

# Run tests
mvn test
```

### 2. Run Locally

#### Option A: Direct Execution

```bash
mvn spring-boot:run
```

The service will be available at `http://localhost:8080/api`.

#### Option B: Docker

```bash
# Build and run with docker-compose
docker-compose up --build

# Or manually build and run
docker build -t service-starter-template:latest .
docker run -p 8080:8080 service-starter-template:latest
```

---

## Architecture

### Package Structure

```
src/main/java/com/sugarfit/service/
├── ServiceStarterApplication.java      # Main Spring Boot entry point
├── controller/                          # HTTP request handlers
│   ├── HealthCheckController.java      # Health check endpoint
│   └── DataProcessorController.java    # Data processing endpoint
├── service/                             # Business logic layer
│   └── DataProcessingService.java      # Data processing service
├── domain/                              # Domain models
│   └── ProcessedData.java              # Core domain entity
├── dto/                                 # Data transfer objects
│   ├── ProcessDataRequest.java         # API request model
│   ├── ProcessDataResponse.java        # API response model
│   └── ErrorResponse.java              # Error response model
└── exception/                           # Exception handling
    ├── ValidationException.java        # Validation errors
    └── GlobalExceptionHandler.java     # Centralized error handling
```

### Layered Architecture

```
┌─────────────────────────────────────┐
│      Controller Layer               │
│  (HTTP requests & responses)        │
└────────────────┬────────────────────┘
                 │
┌────────────────▼────────────────────┐
│      Service Layer                  │
│  (Business logic & validation)      │
└────────────────┬────────────────────┘
                 │
┌────────────────▼────────────────────┐
│      Domain Layer                   │
│  (Core entities & models)           │
└─────────────────────────────────────┘
```

### Key Components

| Component | Purpose |
|-----------|---------|
| **Controllers** | Handle HTTP requests/responses, input validation, routing |
| **Services** | Encapsulate business logic, orchestrate domain objects |
| **Domain Models** | Represent core business entities, operations |
| **DTOs** | Transfer data between HTTP layer and business layer |
| **Exception Handler** | Centralized error handling with consistent responses |
| **Logging** | Structured logging for production monitoring |

---

## API Documentation

### 1. Health Check

**Endpoint:** `GET /api/health`

**Purpose:** Returns the current application status for monitoring and load-balancer integration.

**Response:**
```json
{
  "status": "UP",
  "version": "1.0.0",
  "timestamp": 1706510400000,
  "service": "service-starter-template"
}
```

**Status Codes:**
- `200 OK` - Service is healthy

---

### 2. Data Processor

**Endpoint:** `POST /api/example`

**Purpose:** Processes incoming user data and returns a unique request ID.

**Request Body:**
```json
{
  "userId": "user123",
  "value": 42
}
```

**Success Response (201 Created):**
```json
{
  "status": "SUCCESS",
  "requestId": "123e4567-e89b-12d3-a456-426614174000"
}
```

**Error Response (400 Bad Request):**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "userId is required and cannot be empty",
  "timestamp": "2026-01-29T10:00:00Z",
  "requestId": "error-request-id"
}
```

**Status Codes:**
- `201 Created` - Data processed successfully
- `400 Bad Request` - Invalid input (missing userId/value)
- `500 Internal Server Error` - Unexpected server error

---

## Running the Service

### Local Development

```bash
# Start the service
mvn spring-boot:run

# In another terminal, test the endpoints
curl http://localhost:8080/api/health

curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user123", "value": 42}'
```

### Docker Deployment

```bash
# Build image
docker build -t service-starter-template:latest .

# Run container
docker run -p 8080:8080 service-starter-template:latest

# Or use docker-compose for orchestration
docker-compose up --build
```

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=DataProcessorControllerIntegrationTest

# Run with coverage
mvn test jacoco:report
```

---

## Design Decisions

### 1. **Three-Layer Architecture** (Controller → Service → Domain)

**Why:** Separation of concerns is fundamental to maintainable code. Each layer has a single responsibility:
- **Controllers** handle HTTP/REST concerns
- **Services** handle business logic
- **Domain** models represent core entities

**Benefit:** Teams can work in parallel, testing is simpler, and changes to one layer don't cascade.

---

### 2. **Centralized Exception Handling** (`@RestControllerAdvice`)

**Why:** Instead of handling errors in each controller method, we use a global exception handler.

**Benefit:** 
- Consistent error responses across all endpoints
- Single place to modify error behavior
- Reduces boilerplate in controllers
- Easy to add cross-cutting concerns (logging, metrics)

---

### 3. **Structured Logging with Logback & Logstash**

**Why:** Production systems need parseable logs for monitoring and debugging.

**Benefit:**
- Plain text logs for local development (readable in console)
- JSON-structured logs for production (integrates with ELK, CloudWatch, Datadog)
- Separate log files by format and time
- Supports different profiles (dev/prod) with appropriate settings

---

### 4. **Spring Boot Actuator for Health Checks**

**Why:** Production orchestration tools (Kubernetes, ECS, load balancers) need to know service health.

**Benefit:**
- Simple HTTP endpoint for monitoring
- Extensible with custom health indicators
- Built-in metrics endpoint (`/metrics`)
- Zero additional code for basic health checks

---

### 5. **In-Memory Request Storage (MVP)**

**Why:** Keeps scope minimal for a template. The focus is architectural patterns, not persistence.

**Benefit:**
- Demonstrates clean service/domain separation
- Easy to replace with database when needed
- Thread-safe implementation (CopyOnWriteArrayList)
- Shows how to evolve to persistence without architectural changes

---

### 6. **Maven as Build Tool**

**Why:** Industry standard with broad ecosystem support, easier for organizational standards.

**Benefit:**
- Straightforward dependency management
- Extensive plugin ecosystem
- CI/CD tool integration
- Large community and documentation

---

### 7. **Docker Multi-Stage Build**

**Why:** Optimizes image size and build time.

**Benefit:**
- Build stage includes full Maven environment (~800MB)
- Runtime stage includes only JRE (~200MB)
- Final image is lean and production-ready
- Faster builds due to Docker layer caching

---

## Assumptions & Trade-offs

### Assumptions Made

1. **No Database Required (MVP Phase)**
   - Data is stored in-memory during runtime
   - Assumption: Template is evaluated before full persistence requirements
   - Mitigation: Clean domain model ready for repository pattern integration

2. **Java 17 LTS Minimum**
   - Assumption: Organization has Java 17 support
   - Rationale: Modern language features, long-term support window
   - Fallback: Can downgrade to Java 11 if needed

3. **Spring Boot 3.3.x**
   - Latest stable version with modern features
   - Requires Java 17+
   - Fallback: Spring Boot 2.x for Java 11 compatibility

4. **Synchronous Request Processing**
   - All requests are processed synchronously
   - Assumption: Low-to-medium volume initially
   - Roadmap: Add async processing / message queues when needed

### Trade-offs Made

| Trade-off | Decision | Rationale |
|-----------|----------|-----------|
| **Persistence** | In-memory storage | MVP focus on architecture, not data durability |
| **Authentication** | None implemented | Assumed external API gateway handles auth |
| **Input Validation** | Basic checks | Could use `@Validated` + Bean Validation, added to roadmap |
| **Async Processing** | Not included | Adds complexity, can be layered on later |
| **Circuit Breakers** | Not included | Relevant when calling external services |
| **API Versioning** | Not implemented | Single version for MVP, roadmap item |

---

## Future Roadmap

### Phase 1: Enhanced Data Management (Q2 2026)
- [ ] Integrate PostgreSQL with JPA/Hibernate
- [ ] Add repository layer with Spring Data JPA
- [ ] Implement database migration tool (Flyway/Liquibase)
- [ ] Add unique constraints and indexes

### Phase 2: API Quality (Q3 2026)
- [ ] Implement proper request validation using `@Validated` & Bean Validation API
- [ ] Add API versioning strategy (`/api/v1`, `/api/v2`)
- [ ] Implement pagination and filtering for list endpoints
- [ ] Add OpenAPI/Swagger documentation with Springdoc
- [ ] Implement request/response compression

### Phase 3: Operational Excellence (Q4 2026)
- [ ] Add distributed tracing (Spring Cloud Sleuth + Micrometer)
- [ ] Implement circuit breakers for external service calls (Resilience4j)
- [ ] Add caching layer (Redis/Caffeine)
- [ ] Implement rate limiting and throttling
- [ ] Add comprehensive metrics and monitoring dashboards

### Phase 4: Asynchronous Patterns (Q1 2027)
- [ ] Add message queue integration (Kafka/RabbitMQ)
- [ ] Implement event-driven architecture for certain operations
- [ ] Add async request processing for long-running tasks
- [ ] Event sourcing and CQRS patterns for complex domains

### Phase 5: Enterprise Features (Ongoing)
- [ ] Multi-tenancy support
- [ ] Role-based access control (RBAC)
- [ ] Audit logging for compliance
- [ ] Advanced security (OAuth2, JWT)
- [ ] GraphQL support alongside REST
- [ ] Kubernetes native features (health probes, metrics)

### Backlog Items
- [ ] Add integration tests with Testcontainers
- [ ] CI/CD pipeline templates (GitHub Actions, GitLab CI)
- [ ] Performance testing framework (JMH benchmarks)
- [ ] Security scanning in build pipeline (OWASP, Snyk)
- [ ] Database seeding for development environment
- [ ] Helm charts for Kubernetes deployment

---

## Code Quality Standards

### Testing

This template includes test examples for:
- **Unit Tests:** `DataProcessingServiceTest` - Testing business logic in isolation
- **Integration Tests:** `DataProcessorControllerIntegrationTest` - Testing full request-response cycle

**Goal:** Achieve >80% code coverage with meaningful tests.

### Code Style

- **Lombok:** Reduces boilerplate (getters, setters, constructors)
- **Documentation:** Javadoc on public APIs and complex logic
- **Naming:** Clear, self-documenting variable and method names
- **Formatting:** Standard Spring Boot/Java conventions

### Logging

- **Level Strategy:**
  - `DEBUG` - Detailed business logic flow (development)
  - `INFO` - Key operations (requests, responses)
  - `WARN` - Recoverable errors
  - `ERROR` - Critical failures with stack traces

---

## Contributing

### How to Extend This Template

1. **Add a New Endpoint:**
   ```java
   @PostMapping("/your-endpoint")
   public ResponseEntity<YourResponse> yourEndpoint(@RequestBody YourRequest request) {
       // Validate input
       // Call service
       // Return response
   }
   ```

2. **Add Business Logic:**
   ```java
   @Service
   @Slf4j
   public class YourService {
       public void doSomething() {
           log.info("Doing something");
       }
   }
   ```

3. **Add Tests:**
   - Create test class in `src/test/java` matching package structure
   - Use `@SpringBootTest` for integration tests
   - Use plain JUnit for unit tests

4. **Update Configuration:**
   - Edit `application.yml` for new properties
   - Use `@ConfigurationProperties` for typed configuration classes

---

## Troubleshooting

### Build Issues

**Problem:** `mvn clean package` fails
```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Try again with verbose output
mvn clean package -X
```

**Problem:** Java version mismatch
```bash
# Check Java version
java -version

# Update JAVA_HOME if needed
export JAVA_HOME=/path/to/java17
```

### Runtime Issues

**Problem:** Port 8080 already in use
```bash
# Use environment variable to change port
java -Dserver.port=8081 -jar target/*.jar
```

**Problem:** Docker build fails
```bash
# Clear Docker cache
docker system prune -a

# Rebuild
docker build --no-cache -t service-starter-template:latest .
```

---

## References

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Spring Web Documentation](https://spring.io/guides/gs/spring-boot/)
- [Logback Configuration](http://logback.qos.ch/manual/configuration.html)
- [Docker Best Practices](https://docs.docker.com/develop/dev-best-practices/)
- [REST API Best Practices](https://restfulapi.net/)

---

## License

This template is provided as-is for organizational use. Modify and extend as needed.

---

## Questions?

For questions or suggestions on improving this template, please create an issue or contact the backend architecture team.
