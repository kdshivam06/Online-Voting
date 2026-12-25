# Online Voting API

A Java 17 Spring Boot backend for creating polls, casting votes, and retrieving results. The Maven build declares Spring Boot 4.1.0. Docker Compose configures MySQL 8 and Redis 7.

## Polls and votes

- Create, list, retrieve, update, and delete polls under `/api/polls`.
- Cast a vote at `POST /api/votes` and read a poll tally at `GET /api/polls/{id}/results`.
- The vote service checks existing votes and the vote entity declares a database uniqueness constraint on `(user_id, poll_id)`.
- The poll service caches poll reads and evicts cached results when polls or votes change.

## Local setup

Install Java 17 and Docker with Compose. Set `DB_PASSWORD` and a local base64-encoded `JWT_SECRET` in your shell environment. Keep these values out of Git.

The Dockerfile expects a Maven-built JAR in `target/`. From the repository root:

```sh
./mvnw -DskipTests package
docker compose up --build
```

On Windows, use `mvnw.cmd -DskipTests package` in place of the first command.

The application configures Swagger UI at [localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) and OpenAPI JSON at [localhost:8080/v3/api-docs](http://localhost:8080/v3/api-docs). Dependencies, application startup, and these URLs should be verified together before publishing runtime results.

## Measuring performance

Compare the same poll endpoints with cold and warm caches using identical fixture data and request concurrency. Record the median and 95th-percentile latency, successful requests per second, and error rate. Verify duplicate-vote behavior independently and record the database profile used.
