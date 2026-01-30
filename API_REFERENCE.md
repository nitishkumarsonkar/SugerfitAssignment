# API Quick Reference

## Service Endpoints

### Base URL
```
http://localhost:8080/api
```

---

## 1. Health Check

### Request
```http
GET /health
```

### cURL
```bash
curl http://localhost:8080/api/health
```

### Response (200 OK)
```json
{
  "status": "UP",
  "version": "1.0.0",
  "timestamp": 1706510400000,
  "service": "service-starter-template"
}
```

### Use Cases
- Load balancer health checks
- Service dependency verification
- Monitoring and alerting
- Readiness probes (Kubernetes)

---

## 2. Data Processor

### Request
```http
POST /example
Content-Type: application/json

{
  "userId": "user123",
  "value": 42
}
```

### cURL
```bash
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user123", "value": 42}'
```

### JavaScript/Fetch
```javascript
fetch('http://localhost:8080/api/example', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json'
  },
  body: JSON.stringify({
    userId: 'user123',
    value: 42
  })
})
.then(response => response.json())
.then(data => console.log(data));
```

### Python/Requests
```python
import requests

data = {
    'userId': 'user123',
    'value': 42
}

response = requests.post(
    'http://localhost:8080/api/example',
    json=data
)

print(response.json())
```

### Response (201 Created)
```json
{
  "status": "SUCCESS",
  "requestId": "550e8400-e29b-41d4-a716-446655440000"
}
```

### Response Headers
```
HTTP/1.1 201 Created
Content-Type: application/json
Date: Wed, 29 Jan 2026 10:00:00 GMT
```

---

## Error Responses

### Missing userId (400 Bad Request)
```bash
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"value": 42}'
```

**Response:**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "userId is required and cannot be empty",
  "timestamp": "2026-01-29T10:00:00Z",
  "requestId": "f8d9c3a1-2b4c-4d5e-a6f7-8g9h0i1j2k3l"
}
```

### Missing value (400 Bad Request)
```bash
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "user123"}'
```

**Response:**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "value is required",
  "timestamp": "2026-01-29T10:00:00Z",
  "requestId": "a1b2c3d4-e5f6-4g7h-8i9j-0k1l2m3n4o5p"
}
```

### Empty userId (400 Bad Request)
```bash
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "", "value": 42}'
```

**Response:**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "userId is required and cannot be empty",
  "timestamp": "2026-01-29T10:00:00Z",
  "requestId": "p5o4n3m2-l1k0j9i-8h7g6f5e-d4c3b2a1"
}
```

### Invalid JSON (400 Bad Request)
```bash
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{invalid json}'
```

**Response:**
```json
{
  "error": "VALIDATION_ERROR",
  "message": "Invalid request body format or missing required fields",
  "timestamp": "2026-01-29T10:00:00Z",
  "requestId": "9x8y7z6w-5v4u3t2-s1r0q9p8-o7n6m5l4"
}
```

### Server Error (500 Internal Server Error)
```json
{
  "error": "INTERNAL_SERVER_ERROR",
  "message": "An unexpected error occurred. Please contact support.",
  "timestamp": "2026-01-29T10:00:00Z",
  "requestId": "1a2b3c4d-5e6f-4g7h-8i9j-0k1l2m3n4o5p"
}
```

---

## Status Codes Reference

| Code | Status | Meaning |
|------|--------|---------|
| 200 | OK | Request succeeded (health check) |
| 201 | Created | Resource created successfully (data processor) |
| 400 | Bad Request | Invalid input or malformed request |
| 500 | Internal Server Error | Unexpected server error |

---

## Request Validation Rules

### userId Field
- **Required**: Yes
- **Type**: String
- **Constraints**: Cannot be empty or whitespace
- **Example**: `"user123"`, `"john@example.com"`

### value Field
- **Required**: Yes
- **Type**: Integer
- **Constraints**: Must be a valid integer
- **Example**: `42`, `0`, `-100`

---

## Testing Workflow

### 1. Start the Service
```bash
mvn spring-boot:run
```

Wait for: `Started ServiceStarterApplication in X.XXX seconds`

### 2. Verify Service is Running
```bash
curl http://localhost:8080/api/health
```

Should return 200 with status "UP"

### 3. Test Data Processing
```bash
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "test-user", "value": 99}'
```

Should return 201 with a unique requestId

### 4. Test Validation
```bash
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{}'
```

Should return 400 with validation error

### 5. Monitor Logs
```bash
tail -f logs/application.log
```

Should show request processing logs

---

## Postman Collection

### Health Check Request
```
GET http://localhost:8080/api/health
```

**Tests:**
```javascript
pm.test("Health check returns 200", () => {
  pm.response.to.have.status(200);
});

pm.test("Response has status UP", () => {
  pm.expect(pm.response.json().status).to.equal("UP");
});
```

### Data Processor Request
```
POST http://localhost:8080/api/example
Content-Type: application/json

{
  "userId": "{{userId}}",
  "value": {{value}}
}
```

**Pre-request Script:**
```javascript
pm.environment.set("userId", "user_" + Math.random().toString(36).substr(2, 9));
pm.environment.set("value", Math.floor(Math.random() * 100));
```

**Tests:**
```javascript
pm.test("Data processor returns 201", () => {
  pm.response.to.have.status(201);
});

pm.test("Response has SUCCESS status", () => {
  pm.expect(pm.response.json().status).to.equal("SUCCESS");
});

pm.test("Response has requestId", () => {
  pm.expect(pm.response.json().requestId).to.be.truthy();
});

// Save requestId for later use
pm.environment.set("lastRequestId", pm.response.json().requestId);
```

---

## Docker Testing

### Start Service in Docker
```bash
docker-compose up --build
```

### Wait for Health Check
```bash
# Service should be ready when this returns 200
curl -s http://localhost:8080/api/health

# Or check Docker health status
docker ps --format "{{.Names}}\t{{.Status}}"
```

### Test from Host Machine
```bash
curl http://localhost:8080/api/health
curl -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"userId": "docker-test", "value": 99}'
```

### View Container Logs
```bash
docker-compose logs -f service-starter-template
```

---

## Common Scenarios

### Scenario 1: Process User Data
```bash
# Step 1: Get user data
USER_ID="user123"
VALUE=42

# Step 2: Send to processor
RESPONSE=$(curl -s -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d "{\"userId\": \"$USER_ID\", \"value\": $VALUE}")

# Step 3: Extract requestId
REQUEST_ID=$(echo $RESPONSE | jq -r '.requestId')
echo "Processed with request ID: $REQUEST_ID"
```

### Scenario 2: Batch Processing
```bash
# Process multiple users
for i in {1..5}; do
  curl -X POST http://localhost:8080/api/example \
    -H "Content-Type: application/json" \
    -d "{\"userId\": \"user$i\", \"value\": $((i * 10))}"
done
```

### Scenario 3: Error Handling
```bash
# Send invalid request
RESPONSE=$(curl -s -X POST http://localhost:8080/api/example \
  -H "Content-Type: application/json" \
  -d '{"value": 42}')

# Check for error
if echo $RESPONSE | jq -e '.error' > /dev/null; then
  ERROR=$(echo $RESPONSE | jq -r '.message')
  REQUEST_ID=$(echo $RESPONSE | jq -r '.requestId')
  echo "Error: $ERROR (Request ID: $REQUEST_ID)"
else
  echo "Success"
fi
```

---

## Monitoring & Debugging

### View Recent Requests
```bash
tail -20 logs/application.log | grep "Processing data request"
```

### View Errors
```bash
tail -20 logs/application.log | grep "ERROR"
```

### View All Logs with timestamps
```bash
grep "2026-01-29 10:" logs/application.log
```

### Monitor in Real-time
```bash
# Watch logs as requests come in
tail -f logs/application.log | grep -E "(Processing|ERROR|Exception)"
```

---

## Performance Testing

### Load Testing with Apache Bench
```bash
# Install ab (comes with Apache)
# macOS: already installed

# Single request
ab -n 1 -c 1 http://localhost:8080/api/health

# 1000 requests, 10 concurrent
ab -n 1000 -c 10 http://localhost:8080/api/health
```

### Load Testing with wrk
```bash
# Install wrk
brew install wrk  # macOS
apt-get install wrk  # Ubuntu

# 4 threads, 100 connections, 30 second duration
wrk -t4 -c100 -d30s http://localhost:8080/api/health
```

---

**For more information, see README.md and SETUP.md**
