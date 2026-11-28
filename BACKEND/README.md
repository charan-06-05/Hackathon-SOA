# PS013: SwiftDispatch Logistics - Real-Time Telemetry & Microservices Platform

Complete Spring Boot microservices backend for **SwiftDispatch Logistics**.

---

## 1. System Architecture & Port Map

| Component | Port | Technology | Purpose |
| :--- | :--- | :--- | :--- |
| **Eureka Discovery Server** | `8761` | Spring Cloud Netflix Eureka | Service registration & dynamic discovery |
| **API Gateway** | `8080` | Spring Cloud Gateway (Reactive) | Single client entrypoint, CORS, JWT verification & routing |
| **Auth Service** | `8081` | Spring Boot 3.3.4, JPA, Spring Mail | User registration, Gmail OTP verification, JWT generation |
| **Shipment Service** | `8082` | Spring Boot 3.3.4, JPA, Web | Booking, tracking ID generation, courier assignment, CRUD |
| **Tracking Service** | `8083` | Spring Boot 3.3.4, JPA, Web | Courier GPS telemetry, checkpoint history, status tracking |
| **Notification Service** | `8084` | Spring Boot 3.3.4, JPA, Web | Event-driven status alerts, assignment alerts, read/unread state |
| **PostgreSQL Database** | `5433` | PostgreSQL 16 | Dedicated schemas for each microservice |
| **React Frontend** | `5173` | React 18, Vite, TypeScript | SaaS Logistics Portal |

---

## 2. API Gateway Routing Table

All frontend and mobile requests route through the **API Gateway on port `8080`**:

| Route Pattern | Target Microservice | Public Endpoints | Protected Endpoints |
| :--- | :--- | :--- | :--- |
| `/api/auth/**` | `lb://AUTH-SERVICE` (8081) | `/register`, `/login`, `/verify-otp`, `/resend-otp` | `/profile`, `/users/**` (Admin) |
| `/api/shipments/**` | `lb://SHIPMENT-SERVICE` (8082) | `/track/{trackingId}` | Booking, Status Updates, Courier Assignment, Delete |
| `/api/tracking/**` | `lb://TRACKING-SERVICE` (8083) | `/{trackingId}`, `/{trackingId}/history` | Telemetry GPS updates, Status synchronization |
| `/api/notifications/**` | `lb://NOTIFICATION-SERVICE` (8084) | Internal creation | User alerts, Mark read, Unread count |

---

## 3. Database Setup (PostgreSQL on Port 5433)

Connect to your PostgreSQL instance (running on port `5433`) using pgAdmin 4 or `psql`, and create the four databases:

```sql
CREATE DATABASE swift_auth_db;
CREATE DATABASE swift_shipment_db;
CREATE DATABASE swift_tracking_db;
CREATE DATABASE swift_notification_db;
```

Each microservice uses Hibernate (`ddl-auto: update`) to automatically generate tables, primary keys, and indexes on startup.

---

## 4. Running Microservices in Spring Tool Suite (STS)

### Step 1: Import Maven Modules into STS
1. Open **Spring Tool Suite (STS)**.
2. Select **File** $\rightarrow$ **Import...** $\rightarrow$ **Maven** $\rightarrow$ **Existing Maven Projects**.
3. Set **Root Directory** to `C:\Users\namit\Downloads\SOA PROJECT-2\BACKEND`.
4. Check all modules:
   - `swiftdispatch-backend` (Root Parent)
   - `eureka-server`
   - `api-gateway`
   - `auth-service`
   - `shipment-service`
   - `tracking-service`
   - `notification-service`
5. Click **Finish**. Wait for Maven to finish indexing dependencies.

### Step 2: Configure Environment Variables in STS (Optional)
If your PostgreSQL password is not `root`, configure it in the Run Configurations:
- In STS: **Run** $\rightarrow$ **Run Configurations...** $\rightarrow$ Select your Spring Boot App $\rightarrow$ **Environment** tab $\rightarrow$ Add `DB_PASSWORD=your_password`.

### Step 3: Launch Order (via STS Boot Dashboard)
In the **Boot Dashboard** (bottom-left panel in STS), right-click and start the applications in this exact sequence:

1. **`eureka-server`** (Wait 5-10 seconds until dashboard at `http://localhost:8761` opens)
2. **`auth-service`** (Registers with Eureka as `AUTH-SERVICE`)
3. **`shipment-service`** (Registers with Eureka as `SHIPMENT-SERVICE`)
4. **`tracking-service`** (Registers with Eureka as `TRACKING-SERVICE`)
5. **`notification-service`** (Registers with Eureka as `NOTIFICATION-SERVICE`)
6. **`api-gateway`** (Registers with Eureka as `API-GATEWAY`)

Once started, refresh `http://localhost:8761` to confirm all 5 services appear in the **Instances currently registered with Eureka** table.

---

## 5. Running Microservices via Terminal (PowerShell)

Open separate PowerShell windows for each service:

```powershell
# 1. Eureka Server (8761)
cd "c:\Users\namit\Downloads\SOA PROJECT-2\BACKEND\eureka-server"
..\mvnw.cmd spring-boot:run

# 2. Auth Service (8081)
cd "c:\Users\namit\Downloads\SOA PROJECT-2\BACKEND\auth-service"
..\mvnw.cmd spring-boot:run

# 3. Shipment Service (8082)
cd "c:\Users\namit\Downloads\SOA PROJECT-2\BACKEND\shipment-service"
..\mvnw.cmd spring-boot:run

# 4. Tracking Service (8083)
cd "c:\Users\namit\Downloads\SOA PROJECT-2\BACKEND\tracking-service"
..\mvnw.cmd spring-boot:run

# 5. Notification Service (8084)
cd "c:\Users\namit\Downloads\SOA PROJECT-2\BACKEND\notification-service"
..\mvnw.cmd spring-boot:run

# 6. API Gateway (8080)
cd "c:\Users\namit\Downloads\SOA PROJECT-2\BACKEND\api-gateway"
..\mvnw.cmd spring-boot:run

# 7. React Frontend (5173)
cd "c:\Users\namit\Downloads\SOA PROJECT-2\FRONTEND"
npm run dev
```

---

## 6. Seeded Demo Data Available Out of the Box

Each service automatically seeds rich demo data if its database table is initially empty:

- **Shipments**:
  - `SWD-8942-IN`: Out for Delivery (Courier: Suresh Kumar)
  - `SWD-3180-IN`: In Transit (Courier: Ramesh Verma)
  - `SWD-7705-IN`: Pending (Origin: Kolkata)
- **Tracking Milestones**: Full 5-stage timeline for `SWD-8942-IN` including live GPS coordinates.
- **Notifications**: Real-time delivery and courier assignment alerts matching the frontend.
