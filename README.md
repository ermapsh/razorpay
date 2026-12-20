# Razorpay Microservices Platform

A distributed payment platform built with **Java 25, Spring Boot 4.2, Spring Cloud, PostgreSQL, Redis, Apache Kafka, and Kubernetes**.

The project demonstrates microservices architecture and backend engineering concepts through payment processing, merchant management, API gateway security, idempotency, asynchronous event processing, centralized configuration, and observability.

---

## Architecture

```mermaid
flowchart TD
    Client[Client Applications] --> Gateway[API Gateway :8080]

    Gateway --> Merchant[Merchant Service :9010]
    Gateway --> Payment[Payment Service :9020]
    Gateway --> Operations[Operations Service :9030]
    Gateway --> Vault[Vault Service :9040]

    Merchant --> PostgreSQL[(PostgreSQL)]
    Payment --> PostgreSQL
    Operations --> PostgreSQL
    Vault --> PostgreSQL

    Merchant --> Redis[(Redis)]
    Payment --> Redis
    Operations --> Redis
    Gateway --> Redis
    Vault --> Redis

    Payment --> Kafka[(Apache Kafka)]
    Operations --> Kafka
    Merchant --> Kafka

    Config[Config Server :8888] -. Configuration .-> Gateway
    Config -. Configuration .-> Merchant
    Config -. Configuration .-> Payment
    Config -. Configuration .-> Operations
    Config -. Configuration .-> Vault
```

## Services

| Service / Module | Port | Responsibility |
|---|---:|---|
| API Gateway | 8080 | API entry point, authentication, routing, rate limiting |
| Config Service | 8888 | Centralized external configuration using Spring Cloud Config |
| Merchant Service | 9010 | Merchant onboarding, profiles, and merchant operations |
| Payment Service | 9020 | Payment lifecycle, order processing, idempotency, and scheduled jobs |
| Operations Service | 9030 | Settlement workflows, reconciliation, and operational processing |
| Vault Service | 9040 | Secure credential and sensitive-data management |
| Discovery Service | — | Eureka service-discovery module |
| Common Library | — | Shared DTOs, entities, API responses, utilities, and exception handling |

## Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 25 |
| Framework | Spring Boot 4.2.0 |
| Microservices | Spring Cloud 2026.0.0 |
| API Gateway | Spring Cloud Gateway Server MVC |
| Service Communication | OpenFeign |
| Service Discovery | Netflix Eureka |
| Database | PostgreSQL 16 |
| Caching | Redis 7 |
| Messaging | Apache Kafka |
| Resilience | Resilience4j |
| Distributed Locks | ShedLock |
| ORM | Spring Data JPA / Hibernate |
| Object Mapping | MapStruct |
| Security | JWT, Spring Security Crypto |
| Containerization | Docker, Jib |
| Orchestration | Kubernetes, Kustomize |
| Monitoring | Prometheus, Grafana |
| Distributed Tracing | Zipkin |
| Build Tool | Maven |

---

## Core Engineering Concepts

### API Gateway
- Centralized API entry point.
- Request routing to downstream microservices.
- JWT-based authentication.
- API-key-based request handling.
- Redis-backed rate limiting.
- Shared gateway filters and request processing.

### Payment Processing
- Order and payment lifecycle management.
- Idempotency to prevent duplicate payment processing.
- Configurable payment simulation.
- Payment method-specific processing behavior.
- Scheduled payment and order processing.
- Asynchronous payment events.

### Resilience and Service Communication
- OpenFeign-based inter-service communication.
- Resilience4j circuit breakers.
- Configurable retry policies.
- Connection and read timeouts.
- Failure isolation between dependent services.

### Event-Driven Architecture
Kafka topics:

| Topic | Purpose |
|---|---|
| `payments.events` | Payment lifecycle events |
| `order.events` | Order lifecycle events |
| `refund.events` | Refund processing events |
| `settlement.events` | Settlement events |

### Background Processing
- Scheduled jobs.
- Redis-backed ShedLock for distributed scheduling.
- Webhook retry processing.
- Configurable retry and polling behavior.

### Centralized Configuration
Spring Cloud Config Server provides externalized application configuration.

Configuration can be maintained in a dedicated Git repository:

[razorpay-config-service](https://github.com/ermapsh/razorpay-config-service)

Services import configuration through Spring Config Client.

Environment-specific properties support local development and Kubernetes deployments.

---

## Infrastructure

| Component | Purpose |
|---|---|
| PostgreSQL | Persistent relational storage |
| Redis | Caching, rate limiting, distributed locks, webhook retry support |
| Kafka | Asynchronous event streaming |
| Prometheus | Metrics collection |
| Grafana | Metrics visualization |
| Zipkin | Distributed tracing |

### Database Structure

The PostgreSQL initialization creates separate databases and application users.

| Database | User |
|---|---|
| `razorpay-merchant` | `merchant_user` |
| `razorpay-payments` | `payments_user` |
| `razorpay-operations` | `operations_user` |
| `razorpay-vault` | `vault_user` |

Each service uses its own database credentials.

---

## Kubernetes Deployment

The project includes Kubernetes manifests managed through Kustomize.

### Kubernetes Components

- Namespace: `razorpay-core`
- ConfigMaps for shared application configuration.
- Kubernetes Secrets for credentials.
- Deployments for application services.
- StatefulSets for PostgreSQL, Redis, Kafka, and observability components.
- ClusterIP services for internal communication.
- NodePort exposure for the API Gateway.
- Persistent Volume Claims for stateful workloads.
- Readiness probes for application health checks.

### Kubernetes Directory Structure

```text
k8s/
├── kustomization.yaml
├── k8s-secrets.env
│
├── infra/
│   ├── namespace.yaml
│   └── configmap.yaml
│
├── services/
│   ├── config-service.yaml
│   ├── api-gateway.yaml
│   ├── merchant-service.yaml
│   ├── payment-service.yaml
│   ├── operations-service.yaml
│   └── vault-service.yaml
│
└── stateful/
    ├── postgres.yaml
    ├── redis.yaml
    ├── kafka.yaml
    ├── zipkin.yaml
    ├── prometheus.yaml
    └── grafana.yaml
```

### Prerequisites

- Docker Desktop or another Kubernetes-compatible container runtime.
- A running Kubernetes cluster.
- `kubectl`.
- Kustomize support (`kubectl apply -k`).
- Access to the required container images.

### 1. Configure Kubernetes Secrets

Create `k8s/k8s-secrets.env` locally.

Provide the required values for:

```dotenv
POSTGRES_PASSWORD=

MERCHANT_DB_PASSWORD=
PAYMENTS_DB_PASSWORD=
OPERATIONS_DB_PASSWORD=
VAULT_DB_PASSWORD=

JWT_SECRET=
WEBHOOK_SECRET_ENCRYPTION_KEY=
VAULT_MASTER_KEY=

GIT_USERNAME=
GIT_CONFIG_REPO=
```

Use strong, unique credentials. Never commit this file or expose Secret values in logs or screenshots.

### 2. Deploy the Kubernetes Resources

From the repository root:

```bash
kubectl apply -k k8s/
```

### 3. Verify the Namespace

```bash
kubectl get namespaces
```

### 4. Verify Deployments and Pods

```bash
kubectl get deployments -n razorpay-core

kubectl get statefulsets -n razorpay-core

kubectl get pods -n razorpay-core -o wide
```

### 5. Verify Services

```bash
kubectl get services -n razorpay-core
```

### 6. Access the API Gateway

The Gateway is exposed using NodePort `30080`.

For a local Kubernetes cluster, the access address depends on the cluster networking configuration.

```text
http://localhost:30080
```

### 7. Inspect Application Logs

```bash
kubectl logs deployment/api-gateway -n razorpay-core

kubectl logs deployment/payment-service -n razorpay-core

kubectl logs deployment/merchant-service -n razorpay-core

kubectl logs deployment/operations-service -n razorpay-core

kubectl logs deployment/vault-service -n razorpay-core
```

For PostgreSQL:

```bash
kubectl logs postgres-0 -n razorpay-core
```

### 8. Restart Application Workloads

For Deployments:

```bash
kubectl rollout restart deployment/api-gateway -n razorpay-core
```

For StatefulSets:

```bash
kubectl rollout restart statefulset/postgres -n razorpay-core
```

---

## Observability

The repository includes a Docker Compose configuration for Prometheus, Grafana, and Zipkin.

Start observability components:

```bash
docker compose -f observability/docker-compose.yml up -d
```

### Dashboard URLs

| Tool | URL |
|---|---|
| Grafana | http://localhost:3000 |
| Prometheus | http://localhost:9090 |
| Zipkin | http://localhost:9411 |

Prometheus scrapes application metrics from:

```text
/actuator/prometheus
```

The configured scrape interval is five seconds.

---

## Local Development

### Requirements

- JDK 25
- Maven
- PostgreSQL
- Redis
- Kafka
- Git

Build the shared library first:

```bash
cd common-lib
./mvnw clean install
```

Build individual services:

```bash
cd payment-service
./mvnw clean package
```

Repeat for the required service modules.

### Configuration

Set the Config Server address for local execution:

```bash
export SPRING_CONFIG_IMPORT=configserver:http://localhost:8888
```

Start the Config Service before starting services that depend on it.

Local database and infrastructure connection details should be configured through the local profile or environment variables.

---

## Container Image Build

Application services use Jib Maven Plugin to build and publish container images.

Example:

```bash
cd payment-service
./mvnw clean package
```

The configured image naming convention is:

```text
docker.io/ermapsh/razorpay-payment-service:1.0.0
docker.io/ermapsh/razorpay-payment-service:latest
```

The Kubernetes manifests currently reference the `latest` tag.

---

## Repository

GitHub: [ermapsh/razorpay](https://github.com/ermapsh/razorpay)

Configuration repository: [ermapsh/razorpay-config-service](https://github.com/ermapsh/razorpay-config-service)

---

## Project Goals

This project is intended to demonstrate practical backend engineering and distributed-systems concepts:

- Designing independently deployable microservices.
- Building secure payment APIs.
- Implementing idempotent payment operations.
- Applying event-driven communication with Kafka.
- Managing distributed state using Redis.
- Implementing fault tolerance with Resilience4j.
- Externalizing configuration.
- Containerizing Java services.
- Deploying workloads using Kubernetes.
- Monitoring and tracing distributed applications.

**Note:** This is an engineering and learning project, not a production payment processor. Production use would require additional security hardening, payment-provider integrations, compliance controls, operational procedures, and high-availability design.