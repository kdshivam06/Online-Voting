# Online Voting Application Backend

A robust, secure Spring Boot backend for an Online Voting System featuring JWT Authentication, Poll Management, Real-time Voting, and OpenAPI Swagger documentation.

## Features

- **Authentication & Authorization**: User registration, login, JWT token issuance, and role-based access control (USER / ADMIN).
- **Poll Management**: Create, retrieve, update, and close polls with multiple voting options.
- **Voting Engine**: Secure voting mechanism preventing duplicate votes per user per poll.
- **Caching**: Integration with Redis for fast caching.
- **API Documentation**: Interactive Swagger UI generated via Springdoc OpenAPI.
- **Docker Support**: Containerized setup with `Dockerfile` and `docker-compose.yml` for PostgreSQL and Redis integration.

## Tech Stack

- **Java 17 / Spring Boot 3.x**
- **Spring Security & JWT**
- **Spring Data JPA & Hibernate**
- **PostgreSQL / H2 / Redis**
- **Maven**
- **Docker & Docker Compose**

## Getting Started

### Prerequisites

- Java 17+
- Maven 3.8+ (or included `./mvnw` wrapper)
- Docker & Docker Compose (optional for database & caching)

### Running the Application

1. Clone the repository:
   ```bash
   git clone https://github.com/KDShivam06/Online-Voting.git
   ```

2. Build and run:
   ```bash
   ./mvnw clean spring-boot:run
   ```

3. Access API Documentation:
   Navigate to `http://localhost:8080/swagger-ui.html` or `http://localhost:8080/swagger-ui/index.html`.
