# 🗳️ Secure Online Voting System

A robust, secure, and containerized online voting system backend built with Java, Spring Boot, Spring Security, JWT, MySQL, and Redis.

## Tech Stack
| Technology | Description |
|------------|-------------|
| Java 17 | Programming Language |
| Spring Boot 3.2.5 | Application Framework |
| Spring Security + JWT | Authentication and Authorization |
| MySQL 8.0 | Relational Database |
| Redis 7 | Caching Layer |
| Docker & Docker Compose | Containerization and Orchestration |
| Swagger/OpenAPI | API Documentation |

## Architecture

```text
Client -> Controllers -> Services -> Repositories -> MySQL
                 |              |
                 v              v
        Security Filter Chain (JWT) -> Redis Cache
```

## Prerequisites
- Java 17+
- Maven 3.8+
- Docker & Docker Compose (for containerized)
- MySQL 8.0 (for local dev without Docker)

## Quick Start with Docker
```bash
git clone <repo>
cd online-voting
docker-compose up --build
```
API at http://localhost:8080, Swagger at http://localhost:8080/swagger-ui.html

## Local Development
```bash
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```
Uses H2 in-memory DB, H2 console at /h2-console

## API Endpoints Table

| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/register` | Public | Register a new user |
| POST | `/api/auth/login` | Public | Login to get JWT token |
| POST | `/api/elections` | Admin | Create a new election |
| GET | `/api/elections` | Voter/Admin | List all elections |
| POST | `/api/candidates` | Admin | Add candidate to an election |
| GET | `/api/elections/{id}/candidates` | Voter/Admin | List candidates for an election |
| POST | `/api/votes` | Voter | Cast a vote |
| GET | `/api/elections/{id}/results` | Voter/Admin | Get election results |

## Example curl Requests

1. Register Admin:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Admin User","email":"admin@voting.com","password":"admin123","role":"ADMIN"}'
```

2. Register Voter:
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"name":"John Voter","email":"john@voting.com","password":"voter123","role":"VOTER"}'
```

3. Login (Admin):
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@voting.com","password":"admin123"}'
```
# Save the token: export ADMIN_TOKEN=<token_from_response>

4. Login (Voter):
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"john@voting.com","password":"voter123"}'
```
# Save the token: export VOTER_TOKEN=<token_from_response>

5. Create Election (Admin only):
```bash
curl -X POST http://localhost:8080/api/elections \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{"title":"Presidential Election 2026","description":"National presidential election","startTime":"2026-07-21T00:00:00","endTime":"2026-07-30T23:59:59","status":"ACTIVE"}'
```

6. Add Candidates (Admin only):
```bash
curl -X POST http://localhost:8080/api/candidates \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{"name":"Alice Johnson","party":"Progressive Party","electionId":1}'

curl -X POST http://localhost:8080/api/candidates \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $ADMIN_TOKEN" \
  -d '{"name":"Bob Smith","party":"Conservative Party","electionId":1}'
```

7. List Elections:
```bash
curl -H "Authorization: Bearer $VOTER_TOKEN" http://localhost:8080/api/elections
```

8. List Candidates for Election:
```bash
curl -H "Authorization: Bearer $VOTER_TOKEN" http://localhost:8080/api/elections/1/candidates
```

9. Cast Vote (Voter only):
```bash
curl -X POST http://localhost:8080/api/votes \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $VOTER_TOKEN" \
  -d '{"candidateId":1,"electionId":1}'
```

10. Try Voting Again (should fail with 409):
```bash
curl -X POST http://localhost:8080/api/votes \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $VOTER_TOKEN" \
  -d '{"candidateId":2,"electionId":1}'
```

11. Get Election Results:
```bash
curl -H "Authorization: Bearer $VOTER_TOKEN" http://localhost:8080/api/elections/1/results
```

## Error Responses
```json
{
  "timestamp": "2026-07-21T20:42:43",
  "status": 409,
  "error": "Conflict",
  "message": "User has already voted in this election",
  "path": "/api/votes"
}
```

## Project Structure
```text
.
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── voting
│   │   │           ├── config
│   │   │           ├── controller
│   │   │           ├── dto
│   │   │           ├── entity
│   │   │           ├── exception
│   │   │           ├── repository
│   │   │           ├── security
│   │   │           └── service
│   │   └── resources
│   │       ├── application.yml
│   │       ├── application-dev.yml
│   │       └── application-docker.yml
│   └── test
├── Dockerfile
├── docker-compose.yml
├── pom.xml
└── README.md
```

## License
MIT
