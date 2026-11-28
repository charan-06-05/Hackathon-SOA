# SwiftDispatch Logistics (PS013) - Automated Testing & JaCoCo Guide

This guide documents the JUnit 5 test suite and JaCoCo code coverage configuration implemented across the SwiftDispatch Logistics microservices architecture.

---

## 1. Test Architecture Overview

All tests are implemented using **JUnit 5 (Jupiter)**, **Mockito**, and **AssertJ**.
Database tests utilize isolated **H2 in-memory databases** or mocked repositories, ensuring that your existing PostgreSQL database (`swift_auth_db` on port 5433) is never connected to or modified during test runs.

### Java 24 & Mockito Compatibility Fix
In JDK 24+, the JVM disallows dynamic bytecode agent loading without explicit JVM flags, which caused `Mockito cannot mock this class` when running tests inside STS with Byte Buddy 1.14.x.
To resolve this permanently across all environments:
1. **Subclass Mock Maker**: Configured `src/test/resources/mockito-extensions/org.mockito.plugins.MockMaker` containing `mock-maker-subclass` across all 6 microservices (`auth-service`, `shipment-service`, `tracking-service`, `notification-service`, `api-gateway`, `eureka-server`). This enables Mockito to use dynamic class subclassing instead of JVM agent injection, allowing STS to run tests immediately without custom VM flags.
2. **Byte Buddy & Mockito Upgrade**: Pinned `mockito.version` to `5.14.2` and `byte-buddy.version` to `1.15.11` in `BACKEND/pom.xml`.
3. **Surefire Dynamic Agent Support**: Added `<argLine>@{argLine} -XX:+EnableDynamicAgentLoading</argLine>` in `maven-surefire-plugin`.

### Test Breakdown by Service

| Service | Test Class | Type | Key Test Scenarios Covered |
| :--- | :--- | :--- | :--- |
| **Eureka Server** | `EurekaServerApplicationTests` | Integration | Application context initialization, discovery service registry |
| **Eureka Server** | `EurekaServerConfigTest` | Unit / Config | Port 8761 configuration, standalone mode, self-preservation disabling |
| **API Gateway** | `ApiGatewayApplicationTests` | Integration | Context initialization, gateway discovery locator validation |
| **API Gateway** | `JwtUtilTest` | Unit | JWT generation, claim parsing, email/role/userId extraction, expired & tampered token rejection |
| **API Gateway** | `JwtAuthenticationFilterTest` | Unit / Filter | Public login/register/track endpoint bypass, OPTIONS preflight bypass, missing/invalid token 401 response, header enrichment (`X-User-Email`, `X-User-Role`, `X-User-Id`) |
| **API Gateway** | `ApiGatewayRouteIntegrationTest` | Reactive WebTestClient | Route definitions verification, protected route rejection (401), malformed header validation |
| **Auth Service** | `AuthServiceTest` | Unit / Mockito | Customer registration, duplicate email rejection (400), non-admin admin registration security (403), login success (200), wrong password (401), unknown email (401) |
| **Auth Service** | `JwtServiceTest` | Unit | Token creation, role formatting (`ROLE_CUSTOMER`), expiration validation, signature tamper rejection, malformed string handling |
| **Auth Service** | `UserServiceTest` | Unit / Mockito | Profile retrieval by email, unknown user 404, list all users, get by ID, update user details, delete user, non-existent user deletion 404 |
| **Auth Service** | `UserRepositoryTest` | Data JPA / H2 | Isolated H2 persistence, `findByEmailIgnoreCase`, `existsByEmailIgnoreCase` |
| **Shipment Service** | `ShipmentServiceTest` | Unit / Mockito | Create shipment with tracking ID generation, get shipment by ID, assign courier (`CR-201`), update delivery status, cancel shipment, delete shipment, not found 404 handling |
| **Shipment Service** | `ShipmentRepositoryTest` | Data JPA / H2 | `findByTrackingIdIgnoreCase`, `findByCustomerId`, `findByAssignedCourierId`, `findByStatus` |
| **Tracking Service** | `TrackingServiceTest` | Unit / Mockito | Add checkpoint, history timeline, GPS location update (lat, lng, speed, battery), stage status sync to Shipment Service, combined telemetry lookup |
| **Tracking Service** | `TrackingRepositoryTest` | Data JPA / H2 | `findByTrackingIdIgnoreCaseOrderByCreatedAtAsc`, `findTopByTrackingIdIgnoreCaseOrderByUpdatedAtDesc` |
| **Notification Service** | `NotificationServiceTest` | Unit / Mockito | Create notification, filter by role/user, mark as read, mark all as read, unread notification count, delete notification, not found 404 handling |
| **Notification Service** | `NotificationRepositoryTest` | Data JPA / H2 | `findByUserIdOrderByCreatedAtDesc`, `countByUserIdAndReadFalse`, role-based queries |

---

## 2. Running Tests in Spring Tool Suite (STS)

### Option A: Run Individual Test Class or Method
1. In the **Package Explorer** or **Project Explorer**, expand the target microservice project (e.g., `auth-service`).
2. Navigate to `src/test/java` and open the test file (e.g., `AuthServiceTest.java`).
3. Right-click inside the editor (or right-click the file in the explorer).
4. Select **Run As** &rarr; **JUnit Test** (or press `Alt + Shift + X, T`).
5. The **JUnit View** opens displaying passing tests with green checkmarks.

### Option B: Run All Tests in a Microservice
1. Right-click the microservice project (e.g., `shipment-service`).
2. Select **Run As** &rarr; **JUnit Test**.
3. All unit, repository, and service tests in that project will execute sequentially.

### Option C: Run All Tests via Maven Test in STS
1. Right-click the root project `swiftdispatch-backend` (or any individual service).
2. Select **Run As** &rarr; **Maven test**.
3. The STS console displays test execution output across all modules.

---

## 3. Running Tests via Maven Command Line

Open a terminal or command prompt in the `BACKEND` directory:

```bash
cd "C:\Users\namit\Downloads\SOA PROJECT-2\BACKEND"
```

### Run Tests Across All Microservices
```powershell
.\mvnw.cmd test
```

### Run Tests for a Specific Microservice
```powershell
# Auth Service tests only
.\mvnw.cmd test -pl auth-service

# Shipment Service tests only
.\mvnw.cmd test -pl shipment-service

# Tracking Service tests only
.\mvnw.cmd test -pl tracking-service

# Notification Service tests only
.\mvnw.cmd test -pl notification-service

# API Gateway tests only
.\mvnw.cmd test -pl api-gateway

# Eureka Server tests only
.\mvnw.cmd test -pl eureka-server
```

---

## 4. JaCoCo Code Coverage Reports

The JaCoCo Maven plugin (`0.8.12`) is configured in the parent `pom.xml`.

### Generating Coverage Reports
Run the following Maven command from the `BACKEND` directory:

```powershell
.\mvnw.cmd test jacoco:report
```

### Viewing Coverage Reports
Once the build completes, interactive HTML coverage reports are generated inside each microservice's `target/site/jacoco` folder:

- **Auth Service**: `BACKEND/auth-service/target/site/jacoco/index.html`
- **Shipment Service**: `BACKEND/shipment-service/target/site/jacoco/index.html`
- **Tracking Service**: `BACKEND/tracking-service/target/site/jacoco/index.html`
- **Notification Service**: `BACKEND/notification-service/target/site/jacoco/index.html`
- **API Gateway**: `BACKEND/api-gateway/target/site/jacoco/index.html`
- **Eureka Server**: `BACKEND/eureka-server/target/site/jacoco/index.html`

Open any of these files in your browser (e.g., double-click or drag into Chrome/Edge) to view line-by-line coverage, branch coverage, and package summaries.

---

## 5. Database Safety Guarantee

- **Zero Impact on Production DB**: All repository tests use `@DataJpaTest` with the in-memory H2 database engine (`jdbc:h2:mem:...;MODE=PostgreSQL`).
- No test reads, mutates, or deletes any rows in your PostgreSQL database (`swift_auth_db` on port 5433).
- Inter-service Feign/REST clients (`ShipmentServiceClient`, `NotificationClient`, `TrackingClient`) are mocked via `@Mock` / Mockito, preventing cascade network calls during unit testing.
