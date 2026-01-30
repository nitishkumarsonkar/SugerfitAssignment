# Setup & Getting Started

This guide will help you get the Service Starter Template running locally.

## Prerequisites

### Required
- **Java 17+** (OpenJDK or Oracle JDK)
- **Maven 3.8.0+** 
- **Git** (for version control)

### Optional
- **Docker** (for containerized deployment)
- **Docker Compose** (for orchestration)
- **cURL** or **Postman** (for testing APIs)

## Installation

### macOS

#### Install Java 17
```bash
# Using Homebrew
brew install openjdk@17

# Add to your shell profile (~/.zshrc or ~/.bash_profile)
export JAVA_HOME=$(/usr/libexec/java_home -v 17)
export PATH=$JAVA_HOME/bin:$PATH

# Reload shell
source ~/.zshrc
```

#### Install Maven
```bash
# Using Homebrew
brew install maven

# Verify installation
mvn --version
```

#### Install Docker (Optional)
```bash
# Download Docker Desktop from https://www.docker.com/products/docker-desktop
# Or use Homebrew
brew install --cask docker
```

### Linux (Ubuntu/Debian)

#### Install Java 17
```bash
sudo apt update
sudo apt install openjdk-17-jdk

# Verify
java -version
```

#### Install Maven
```bash
sudo apt install maven

# Verify
mvn --version
```

### Windows

1. **Java 17**: Download from [oracle.com](https://www.oracle.com/java/technologies/downloads/)
2. **Maven**: Download from [maven.apache.org](https://maven.apache.org/download.cgi)
3. **Docker** (Optional): Download [Docker Desktop for Windows](https://www.docker.com/products/docker-desktop)

## Clone & Build

```bash
# Clone the repository
git clone <repository-url>
cd SugarfitAssignment

# Verify Java and Maven
java -version
mvn --version
```

## Build the Project

```bash
# Clean and build
mvn clean package

# Or skip tests for faster build
mvn clean package -DskipTests
```

After a successful build, you'll see:
```
[INFO] BUILD SUCCESS
```

## Running the Service

### Option 1: Direct Execution with Maven

```bash
# Start the service
mvn spring-boot:run
```

The service will start on `http://localhost:8080/api`

**Console output should show:**
```
Tomcat started on port(s): 8080 (http)
Started ServiceStarterApplication in X.XXX seconds
```

### Option 2: Run from JAR

```bash
# Build first
mvn clean package

# Run the JAR
java -jar target/service-starter-template-1.0.0.jar
```

### Option 3: Docker

#### Build Docker Image
```bash
docker build -t service-starter-template:latest .
```

#### Run Container
```bash
docker run -p 8080:8080 service-starter-template:latest
```

#### Using Docker Compose
```bash
# Build and start
docker-compose up --build

# Run in background
docker-compose up --build -d

# Stop
docker-compose down
```

## Testing the Service

### Health Check Endpoint

```bash
curl http://localhost:8080/api/health
```

**Expected Response:**
```json
{
  "status": "UP",
  "version": "1.0.0",
  "timestamp": 1706510400000,
  "service": "service-starter-template"
}
```

### Data Processor Endpoint

```bash
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user123", "value": 42}'
```

**Expected Response (201 Created):**
```json
{
  "status": "SUCCESS",
  "requestId": "550e8400-e29b-41d4-a716-446655440000"
}
```

### Test Error Handling

```bash
# Missing userId (should return 400)
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"value": 42}'
```

**Expected Response (400 Bad Request):**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "userId is required and cannot be empty",
  "timestamp": "2026-01-29T10:00:00Z",
  "requestId": "error-request-id"
}
```

## Running Tests

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=DataProcessorControllerIntegrationTest
mvn test -Dtest=DataProcessingServiceTest
```

### Run Tests with Coverage
```bash
mvn test jacoco:report
```

Coverage report will be generated at: `target/site/jacoco/index.html`

## IDE Setup

### IntelliJ IDEA

1. **Open Project**
   - File → Open → Select `SugarfitAssignment` folder
   - Let IntelliJ index the project

2. **Configure SDK**
   - File → Project Structure → Project
   - Select JDK 17
   - Click "OK"

3. **Run/Debug**
   - Right-click `ServiceStarterApplication.java` → Run
   - Or press `Ctrl+Shift+R` (Windows) / `Cmd+Shift+R` (macOS)

### VS Code

1. **Install Extensions**
   - Extension Pack for Java
   - Spring Boot Extension Pack

2. **Open Folder**
   - File → Open Folder → Select `SugarfitAssignment`

3. **Run**
   - Press `Ctrl+Shift+D` (Debug)
   - Select "Spring Boot" from dropdown

### Eclipse

1. **Import Project**
   - File → Import → Existing Maven Projects
   - Select `SugarfitAssignment` folder

2. **Configure JDK**
   - Window → Preferences → Java → Installed JREs
   - Add JDK 17

3. **Run**
   - Right-click project → Run As → Spring Boot App

## Logs

### View Logs Locally

```bash
# Console logs (when running with mvn spring-boot:run)
# Will be displayed in the terminal

# File logs
tail -f logs/application.log
```

### Log Locations

- **Plain text**: `logs/application.log`
- **Structured JSON**: `logs/application-json.log` (production profile)
- **Size-limited**: `logs/application-YYYY-MM-DD.N.log`

## Environment Configuration

### Change Server Port

```bash
# Via Maven
mvn spring-boot:run -Dserver.port=8081

# Via JAR
java -Dserver.port=8081 -jar target/service-starter-template-1.0.0.jar

# Via application.yml
# Edit src/main/resources/application.yml and change:
# server:
#   port: 8081
```

### Switch to Production Profile

```bash
# Via Maven
mvn spring-boot:run -Dspring.profiles.active=prod

# Via JAR
java -Dspring.profiles.active=prod -jar target/service-starter-template-1.0.0.jar

# Via Docker
docker run -e SPRING_PROFILES_ACTIVE=prod -p 8080:8080 service-starter-template:latest
```

## Troubleshooting

### Maven Build Fails

**Error:** `Cannot find a match for dependency`

```bash
# Clear Maven cache
rm -rf ~/.m2/repository

# Try again
mvn clean package
```

**Error:** `JAVA_HOME is not defined`

```bash
# Set JAVA_HOME for current session
export JAVA_HOME=/path/to/java17

# Make permanent by adding to ~/.zshrc or ~/.bash_profile
echo 'export JAVA_HOME=$(/usr/libexec/java_home -v 17)' >> ~/.zshrc
source ~/.zshrc
```

### Port Already in Use

**Error:** `Address already in use: bind`

```bash
# Option 1: Kill process on port 8080
lsof -i :8080
kill -9 <PID>

# Option 2: Use different port
mvn spring-boot:run -Dserver.port=8081
```

### Docker Build Issues

**Error:** `Dockerfile not found`

```bash
# Ensure you're in the project root
cd /Users/nitishsonkar/Downloads/projects/SugarfitAssignment
docker build -t service-starter-template:latest .
```

**Error:** `Docker daemon is not running`

```bash
# macOS
open /Applications/Docker.app

# Or use docker-compose which may handle this automatically
docker-compose up --build
```

## Development Workflow

### 1. Make Code Changes
Edit files in `src/main/java` or `src/test/java`

### 2. Rebuild (Optional)
```bash
mvn clean compile
```

### 3. Run Tests
```bash
mvn test
```

### 4. Start Service
```bash
mvn spring-boot:run
```

### 5. Test Endpoints
```bash
curl http://localhost:8080/api/health
```

### 6. View Logs
```bash
tail -f logs/application.log
```

## Next Steps

1. **Read the README**: `README.md` for architecture and design decisions
2. **Explore Code**: Start with `ServiceStarterApplication.java`
3. **Add Features**: Follow the template patterns to extend functionality
4. **Write Tests**: Add tests to `src/test/java` for new features
5. **Deploy**: Use Docker to containerize and deploy

## Quick Reference

| Command | Purpose |
|---------|---------|
| `mvn clean package` | Build the entire project |
| `mvn spring-boot:run` | Run locally |
| `mvn test` | Run all tests |
| `docker-compose up --build` | Run in Docker |
| `curl http://localhost:8080/api/health` | Test health endpoint |
| `tail -f logs/application.log` | View live logs |

## Additional Resources

- [Spring Boot Docs](https://spring.io/projects/spring-boot)
- [Maven Guide](https://maven.apache.org/guides/)
- [Docker Docs](https://docs.docker.com/)
- [Java 17 Features](https://openjdk.org/projects/jdk/17/)

---

**Need Help?** Check the README.md Troubleshooting section or contact the team.
