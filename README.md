# Razorpay Microservices Platform

A Spring Boot microservices architecture modeling core payment gateway capabilities—API routing & rate limiting, merchant management, payment processing & idempotency, operations/settlements, vault/auth, shared domain utilities, GitHub-backed centralized configuration, event streaming, and observability.

## Architecture & Services

| Component / Service | Default Port | Responsibility |
| :--- | :--- | :--- |
| **razorpay-config-service** | — | Spring Cloud Config Server fetching service configs from the GitHub config repository (`https://github.com/ermapsh/razorpay-config-service`) |
| **api-gateway-service** | `8080` | Entry point, auth/gateway filtering, request routing, and rate limiting |
| **merchant-service** | `9010` | Merchant onboarding, profiles, and merchant-scoped operations |
| **payment-service** | `9020` | Payment lifecycle, idempotency, order/payment persistence, and scheduled jobs |
| **operations-service** | `9030` | Settlements, operational workflows, and reconciliation |
| **vault-service** | `9040` | Auth/credentials/sensitive data handling |
| **common-lib** | — | Shared DTOs, `ApiResponse<?>`, `BaseEntity`, `Money`, enums, and global exception handling |

## Centralized GitHub Configuration

Service properties are externalized via **Spring Cloud Config** backed by GitHub (`https://github.com/ermapsh/razorpay-config-service`):

* **Config Server (`razorpay-config-service`)**: Connects to the GitHub repository URI/branch and serves environment- and service-specific YAML/properties files (e.g., `application.yml`, `api-gateway-service.yml`, `payment-service.yml`, or profile variants like `-local` / `-dev`).
* **Client Services**: Pull configuration from `razorpay-config-service` on startup (via `spring.config.import=optional:configserver:...` or `spring.cloud.config.uri`).
* **Private Repo / Credentials**: If the GitHub config repository is private, configure GitHub personal access token / SSH credentials on `razorpay-config-service` (via environment variables or config server properties).
* **Refreshing Config Changes**: Update property files in the GitHub repository, commit/push to the configured branch, and refresh `razorpay-config-service` / target services (e.g., via `/actuator/refresh` or restarting the affected service).

## Infrastructure & Observability

* **PostgreSQL**: Primary relational storage (`ddl-auto: update`, `PostgreSQLDialect`)
* **Redis**: Caching, distributed locks (e.g., ShedLock), rate limiting, and webhook retry queues (`webhook-retry`)
* **Apache Kafka**: Asynchronous event-driven messaging across topics (`payments.events`, `order.events`, `refund.events`, `settlement.events`)
* **Prometheus & Grafana**: Metrics scraping via `/actuator/prometheus` (every `5s`) and visualization (`http://localhost:3000`, Prometheus at `http://localhost:9090`)
* **Zipkin**: Distributed tracing (`http://localhost:9411`, `/api/v2/spans`)

## Prerequisites

* **Java** (JDK 21+ / 25 as configured in your environment) & **Maven**
* **Docker & Docker Compose** (for PostgreSQL, Redis, Kafka, Prometheus, Grafana, and Zipkin)
* GitHub access for `razorpay-config-service` (`https://github.com/ermapsh/razorpay-config-service`)

## Local Setup & Running

### 1. Start Observability & Infrastructure
From the project root:

```bash
docker compose -f observability/docker-compose.yml up -d