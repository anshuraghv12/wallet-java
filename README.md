# Wallet Service

A simple, production-oriented Wallet Service built with Spring Boot 3 and Java 17.

Features
- POST /api/v1/wallet — deposit or withdraw from a wallet
- GET /api/v1/wallets/{walletId} — get current balance
- Optimistic locking with retries to handle high concurrency
- Liquibase for DB migrations
- Dockerfile and docker-compose for running app + Postgres

Architecture
- Controller -> Service -> Repository (Spring Data JPA)
- Entity: `Wallet` (id: UUID, balance: BIGINT, version: optimistic lock)
- Service layer is transactional and implements retry on optimistic lock failures.
- Global exception handling with `@RestControllerAdvice` and meaningful JSON errors.

Concurrency strategy
- Uses optimistic locking via `@Version` field on the `Wallet` entity.
- The `WalletService.processOperation` method retries up to 5 times when an optimistic locking failure occurs.
- This avoids 500 errors caused by concurrency; clients may receive 409 Conflict if retries are exhausted.

How to run
- Using Docker Compose:
  1. Set environment variables if needed (defaults are provided in compose file).
  2. Run: `docker compose up --build`
  3. API will be available on port 8080.

Endpoints
- POST /api/v1/wallet
  Request body:
  {
    "walletId": "<uuid>",
    "operationType": "DEPOSIT" | "WITHDRAW",
    "amount": 1000
  }
- GET /api/v1/wallets/{walletId}

Testing
- Unit tests use MockMvc for controller tests.
- A concurrency integration-style test runs against an H2 in-memory DB to validate optimistic locking behavior.

Notes
- Configure DB via environment variables: `SPRING_DATASOURCE_URL`, `SPRING_DATASOURCE_USERNAME`, `SPRING_DATASOURCE_PASSWORD`.
- Liquibase changelog located at `src/main/resources/db/changelog/db.changelog-master.yaml`.

