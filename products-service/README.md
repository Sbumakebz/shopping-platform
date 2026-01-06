# 🛒 Product Service

The **Product Service** is a high-performance catalog management microservice designed for the shopping platform. It is engineered using **Hexagonal Architecture** and leverages **Redis Caching** to provide sub-millisecond response times for product discovery.

---

## 🏛 Architecture: Hexagonal (Ports & Adapters)

This service follows the **Hexagonal Architecture** pattern to ensure the business logic remains decoupled from infrastructure and external APIs.

🛠 Tech Stack

    Java 21 & Spring Boot 4.0.1

    Persistence: PostgreSQL

    Caching: Redis (Spring Data Redis)

    Security: Spring Security OAuth2 (Jose/JWT)

    Testing: JUnit 5, Mockito, Testcontainers

    Quality: JaCoCo (80% Coverage Gate)

**⚙️ Configuration**
Property	Default	Purpose
spring.cache.type	redis	Activates Redis as the cache manager
spring.data.redis.host	localhost	Redis connection endpoint
spring.datasource.url	jdbc:postgresql://...	PostgreSQL connection string

📦 Build & Deployment

Build a Docker image using Cloud Native Buildpacks:
Bash

Running the App
Bash

./gradlew bootRun

    Swagger UI: http://localhost:8080/swagger-ui/index.html

🧪 Testing & Quality Gate

The project maintains a 100% pass rate across three testing tiers:

    Unit Tests: Business logic and mapping validation.

    Web Slices: REST adapters and @PreAuthorize security constraints.

    Integration Tests: Full-stack verification of Redis caching using Testcontainers.

Code Coverage

We enforce a 80% minimum code coverage threshold via JaCoCo.
Bash

# Run tests and verify the coverage gate
./gradlew test jacocoTestCoverageVerification

Report Path: build/reports/jacoco/test/html/index.html

./gradlew bootBuildImage --imageName=platform/product-service:latest


Would you like me to help you set up a `docker-compose.yml` to match this `product-service` configura

* **Domain Layer**: Contains core entities (`Product`) and business rules, free from framework dependencies.
* **Application Layer (Ports)**: Defines the interfaces (`ProductQueryService`) that describe the system requirements.
* **Infrastructure Layer (Adapters)**:
    * **Inbound Adapters**: REST Controllers (`ProductController`) handling HTTP requests.
    * **Outbound Adapters**: Persistence implementations connecting to **PostgreSQL** and **Redis**.

---

## ⚡ High-Performance Redis Caching

The service implements the **Cache-Aside Pattern** to minimize database load and reduce latency for high-traffic endpoints.



* **Logic**: Data is first sought in Redis; if a "cache miss" occurs, it is retrieved from PostgreSQL and stored in Redis for future requests.
* **Endpoints**: Caching is enabled for `all()`, `byId()`, and `byCategory()`.
* **Resilience**: Integration tests verify caching behavior against real Redis instances using **Testcontainers**.

---

## 🔐 Security: Method-Level JWT Authorization

Security is enforced as an **OAuth2 Resource Server** with granular, method-level control.

* **Mechanism**: Uses Spring Security's `@PreAuthorize` annotation.
* **Requirement**: Every request must provide a valid JWT with the `SCOPE_read` authority.
* **Stateless**: No session state is maintained; identity is verified per-request via JWT signatures.

```java
@PreAuthorize("hasAuthority('SCOPE_read')")
@GetMapping("/category/{categoryId}")
public List<Product> byCategory(@PathVariable String categoryId) { ... }

