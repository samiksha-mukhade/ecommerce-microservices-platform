# 🛒 Cloud-Native E-Commerce Microservices Platform

A production-ready, event-driven **E-Commerce Backend Platform** built using **Java 21**, **Spring Boot**, **Spring Cloud**, **Apache Kafka**, **Redis**, **Keycloak (OAuth2/JWT)**, **Zipkin**, and **Docker**.

---

## 🏗️ System Architecture

```text
[Client / Postman]
        │
        ▼ (JWT Bearer Token)
┌───────────────────┐       ┌─────────────────────┐
│    API Gateway    │──────▶│ Keycloak (OAuth2)   │
│    (Port: 8080)   │       │ (Port: 8180)        │
└─────────┬─────────┘       └─────────────────────┘
          │
          ├──────────────────┬──────────────────┐
          ▼                  ▼                  ▼
┌──────────────────┐ ┌──────────────────┐ ┌──────────────────┐
│   User Service   │ │ Product Service  │ │  Order Service   │
│   (Port: 8081)   │ │   (Port: 8082)   │ │   (Port: 8083)   │
└────────┬─────────┘ └────┬───────┬─────┘ └────┬───────┬─────┘
         │                │       │            │       │
         ▼                ▼       ▼            ▼       ▼
   [MySQL: user_db]  [Redis] [MySQL: prod] [MySQL: ord] [Apache Kafka]
                                ▲                         │
                                └─────────────────────────┘
                                  (Async Stock Deduction)
```

---

## 🚀 Tech Stack & Key Features

* **Core Backend:** Java 21, Spring Boot, Spring Data JPA, Hibernate, Maven
* **Spring Cloud Infrastructure:**
    * **Netflix Eureka (`8761`):** Dynamic Service Discovery & Registration
    * **Spring Cloud Config Server (`8889`):** Centralized Externalized Configuration (`config-repo`)
    * **Spring Cloud Gateway (`8080`):** Single Entry Point, Dynamic Routing & Load Balancing
* **Event-Driven Architecture:** **Apache Kafka (`9092`)** & **Kafka UI (`8090`)** for asynchronous order events and automatic inventory deduction
* **Distributed Caching:** **Redis (`6379`)** using Cache-Aside pattern (`@Cacheable`, `@CachePut`, `@CacheEvict`) with JSON serialization & TTL
* **Security & IAM:** **Keycloak (`8180`)**, OAuth2 Resource Server, Stateless JWT validation, and Role-Based Access Control (`ADMIN`, `CUSTOMER`)
* **Fault Tolerance:** **Resilience4j** Circuit Breaker with custom fallback mechanisms and intelligent exception filtering
* **Distributed Tracing:** **Zipkin (`9411`)** & **Micrometer Tracing** for end-to-end request latency monitoring
* **Testing & CI/CD:** **JUnit 5**, **Mockito** unit tests, and automated **GitHub Actions** CI pipeline
* **Containerization:** Multi-stage **Dockerfiles** and full-stack **Docker Compose** orchestration

---

## 📊 Microservices & Ports Overview

| Service / Component | Port | Description |
| :--- | :--- | :--- |
| **API Gateway** | `8080` | Central routing, JWT validation, and RBAC enforcement |
| **User Service** | `8081` | User registration, profiles, and address management |
| **Product Service** | `8082` | Product catalog, Redis caching, and Kafka stock consumer |
| **Order Service** | `8083` | Shopping cart, order checkout, Resilience4j & Kafka producer |
| **Eureka Server** | `8761` | Service registry dashboard |
| **Config Server** | `8889` | Centralized properties configuration server |
| **Keycloak** | `8180` | Identity & Access Management (OAuth2 / OIDC) |
| **Kafka UI** | `8090` | Web dashboard for monitoring Kafka topics and messages |
| **Zipkin UI** | `9411` | Distributed tracing dashboard |
| **Redis** | `6379` | In-memory distributed cache |

---

## ⚙️ How to Run the Project

### 1. Run Full Stack with Docker Compose
Ensure Docker Desktop is running, then execute:
```bash
docker compose up -d --build
```

### 2. Run Locally for Development
1. Start infrastructure services:
   ```bash
   docker compose up -d kafka kafka-ui redis zipkin keycloak
   ```
2. Start Spring Boot services in sequence:
   `Eureka Server` ➔ `Config Server` ➔ `API Gateway` ➔ `User Service` ➔ `Product Service` ➔ `Order Service`

---

## 🧪 Running Unit Tests
```bash
mvn clean test
```
