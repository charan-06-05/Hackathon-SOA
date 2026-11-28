# SwiftDispatch Logistics (PS013) — Postman API Guide & REST Specification

**Project**: PS013 Real-Time Logistics Telemetry & Courier Tracking Platform  
**Architecture**: Spring Boot 3.3.4 Microservices + Spring Cloud Eureka Discovery + Spring Cloud Gateway + PostgreSQL 18  
**Authentication**: BCrypt Password Validation + JJWT Bearer Tokens (Direct Authentication)

---

## 1. Service Port and URL Architecture

| Component | Port | Base URL | Role / Purpose |
| :--- | :---: | :--- | :--- |
| **Eureka Discovery Server** | `8761` | `http://localhost:8761` | Service Registration & Dynamic Heartbeat Discovery |
| **Spring Cloud API Gateway** | `8080` | `http://localhost:8080` | Central Entrypoint, JWT Validation Filter & Route Dispatch |
| **Auth Service** | `8081` | `http://localhost:8081` | Identity, BCrypt Passwords, JJWT Issuance (`swift_auth_db`) |
| **Shipment Service** | `8082` | `http://localhost:8082` | Shipment CRUD, Parcel Weights, Courier Assignments |
| **Tracking Service** | `8083` | `http://localhost:8083` | Real-time Telemetry, Checkpoints, GPS Coordinates |
| **Notification Service** | `8084` | `http://localhost:8084` | Event-driven Status Alerts, User Inbox |
| **PostgreSQL 18** | `5433` | `localhost:5433` | Shared Enterprise Database: `swift_auth_db` |
| **React Frontend (Vite)** | `5173` | `http://localhost:5173` | React 18 + TypeScript + Tailwind CSS UI |

---

## 2. Authentication Headers

All protected endpoints require the following header:
```http
Authorization: Bearer <JWT_TOKEN>
```
To obtain a token, execute `POST http://localhost:8080/api/auth/login`.

---

## 3. Endpoints Specification

### A. Authentication & Identity Service

#### 1. User Login (Direct BCrypt & Immediate JWT)
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/login`
- **Headers**: `Content-Type: application/json`
- **Request Body**:
  ```json
  {
    "email": "rajesh.sharma@example.com",
    "password": "password123"
  }
  ```
- **Expected Status**: `200 OK`
- **Response**:
  ```json
  {
    "success": true,
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "userId": "CUST-1001",
    "role": "CUSTOMER",
    "fullName": "Rajesh Sharma",
    "email": "rajesh.sharma@example.com",
    "avatarUrl": "https://ui-avatars.com/api/?name=Rajesh+Sharma&background=2563EB&color=fff&size=150",
    "message": "Login successful."
  }
  ```

#### 2. User Registration
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/auth/register`
- **Headers**: `Content-Type: application/json`
- **Request Body**:
  ```json
  {
    "fullName": "Rahul Verma",
    "email": "rahul.verma@example.com",
    "phone": "+91-9876500001",
    "password": "securePass2025",
    "role": "CUSTOMER",
    "city": "Mumbai",
    "state": "Maharashtra"
  }
  ```
- **Expected Status**: `201 Created`

---

### B. Shipment Management Service (Full CRUD)

#### 1. Create New Shipment (POST)
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/shipments`
- **Headers**:
  - `Content-Type: application/json`
  - `Authorization: Bearer <JWT_TOKEN>`
- **Request Body**:
  ```json
  {
    "customerId": "CUST-1001",
    "customerName": "Rajesh Sharma",
    "customerEmail": "rajesh.sharma@example.com",
    "customerPhone": "+91-9876543210",
    "sender": {
      "senderName": "Rajesh Sharma",
      "senderPhone": "+91-9876543210",
      "senderAddress": "Flat 402, Green Acres",
      "senderCity": "Mumbai",
      "senderState": "Maharashtra",
      "senderPincode": "400001",
      "senderLat": 19.0760,
      "senderLng": 72.8777
    },
    "receiver": {
      "receiverName": "Amit Verma",
      "receiverPhone": "+91-9811223344",
      "receiverAddress": "Cyber City Tech Park",
      "receiverCity": "Gurugram",
      "receiverState": "Haryana",
      "receiverPincode": "122002",
      "receiverLat": 28.4595,
      "receiverLng": 77.0266
    },
    "packageInfo": {
      "packageType": "ELECTRONICS",
      "description": "Graphic tablet with stylus",
      "weight": 1.8,
      "priority": "EXPRESS",
      "dimensions": "35x25x5 cm"
    },
    "notes": "Fragile handle with care",
    "price": 540.0
  }
  ```
- **Expected Status**: `201 Created`

#### 2. List All Shipments (GET)
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/shipments`
- **Headers**: `Authorization: Bearer <JWT_TOKEN>`
- **Query Params (Optional)**: `?status=PENDING&customerId=CUST-1001&courierId=CR-201`
- **Expected Status**: `200 OK`

#### 3. Get Shipment By ID or Tracking ID (GET)
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/shipments/{id}`
- **Headers**: `Authorization: Bearer <JWT_TOKEN>`
- **Expected Status**: `200 OK`

#### 4. General Shipment Update (PUT)
- **Method**: `PUT`
- **URL**: `http://localhost:8080/api/shipments/{id}`
- **Headers**:
  - `Content-Type: application/json`
  - `Authorization: Bearer <JWT_TOKEN>`
- **Request Body**:
  ```json
  {
    "notes": "Updated delivery instructions: Please call gate security prior to arrival",
    "receiver": {
      "receiverName": "Amit Verma",
      "receiverPhone": "+91-9811223344",
      "receiverAddress": "Tower B, 14th Floor, Cyber City",
      "receiverCity": "Gurugram",
      "receiverState": "Haryana",
      "receiverPincode": "122002",
      "receiverLat": 28.4595,
      "receiverLng": 77.0266
    }
  }
  ```
- **Role Permissions**:
  - **CUSTOMER**: Can update sender, receiver, packageInfo, and notes on their own `PENDING` shipments.
  - **COURIER**: Can update status, currentLocation, and notes on assigned shipments.
  - **ADMIN**: Full access to modify all shipment fields.
- **Expected Status**: `200 OK`

#### 5. Update Status & Location (PUT)
- **Method**: `PUT`
- **URL**: `http://localhost:8080/api/shipments/{id}/status`
- **Headers**:
  - `Content-Type: application/json`
  - `Authorization: Bearer <JWT_TOKEN>`
- **Request Body**:
  ```json
  {
    "status": "IN_TRANSIT",
    "location": "Sector 29 Sorting Hub, Gurugram",
    "lat": 28.4650,
    "lng": 77.0500,
    "notes": "Departed regional warehouse"
  }
  ```
- **Expected Status**: `200 OK`

#### 6. Assign Courier (PUT)
- **Method**: `PUT`
- **URL**: `http://localhost:8080/api/shipments/{id}/assign`
- **Headers**:
  - `Content-Type: application/json`
  - `Authorization: Bearer <JWT_TOKEN>`
- **Request Body**:
  ```json
  {
    "courierId": "CR-201",
    "courierName": "Suresh Kumar",
    "courierPhone": "+91-9900112233"
  }
  ```
- **Expected Status**: `200 OK`

#### 7. Delete Shipment (DELETE — Admin Only)
- **Method**: `DELETE`
- **URL**: `http://localhost:8080/api/shipments/{id}`
- **Headers**: `Authorization: Bearer <ADMIN_JWT_TOKEN>`
- **Expected Status**: `200 OK`

#### 8. Public Guest Tracking Lookup (GET — No Auth Required)
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/shipments/track/{trackingId}`
- **Expected Status**: `200 OK`

---

### C. Real-Time Telemetry & Tracking Service

#### 1. Query Tracking Timeline
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/tracking/{trackingId}`
- **Headers**: `Authorization: Bearer <JWT_TOKEN>`
- **Expected Status**: `200 OK`

#### 2. Query Checkpoint History
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/tracking/{trackingId}/history`
- **Headers**: `Authorization: Bearer <JWT_TOKEN>`
- **Expected Status**: `200 OK`

#### 3. Post Milestone Checkpoint
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/tracking/{trackingId}/checkpoint`
- **Headers**:
  - `Content-Type: application/json`
  - `Authorization: Bearer <JWT_TOKEN>`
- **Request Body**:
  ```json
  {
    "location": "Pune Logistics Hub",
    "status": "In Transit",
    "description": "Package arrived at regional sorting center",
    "latitude": 18.5204,
    "longitude": 73.8567
  }
  ```
- **Expected Status**: `201 Created`

#### 4. Post Live GPS Telemetry
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/tracking/{trackingId}/location`
- **Headers**:
  - `Content-Type: application/json`
  - `Authorization: Bearer <JWT_TOKEN>`
- **Request Body**:
  ```json
  {
    "lat": 18.5204,
    "lng": 73.8567,
    "cityName": "Pune",
    "courierId": "CR-201",
    "updateSource": "mobile_app_gps"
  }
  ```
- **Expected Status**: `200 OK`

---

### D. Notification Service

#### 1. Get User Notifications
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/notifications?userId=CUST-1001`
- **Headers**: `Authorization: Bearer <JWT_TOKEN>`
- **Expected Status**: `200 OK`

#### 2. Get Unread Notification Count
- **Method**: `GET`
- **URL**: `http://localhost:8080/api/notifications/unread-count?userId=CUST-1001`
- **Headers**: `Authorization: Bearer <JWT_TOKEN>`
- **Expected Status**: `200 OK`

#### 3. Create Notification Alert
- **Method**: `POST`
- **URL**: `http://localhost:8080/api/notifications`
- **Headers**:
  - `Content-Type: application/json`
  - `Authorization: Bearer <JWT_TOKEN>`
- **Request Body**:
  ```json
  {
    "title": "Delivery Update",
    "message": "Your parcel is arriving today.",
    "type": "status_update",
    "targetRole": "customer",
    "referenceId": "SWD-8942-IN",
    "userId": "CUST-1001"
  }
  ```
- **Expected Status**: `201 Created`

#### 4. Mark Notification As Read
- **Method**: `PUT`
- **URL**: `http://localhost:8080/api/notifications/{id}/read`
- **Headers**: `Authorization: Bearer <JWT_TOKEN>`
- **Expected Status**: `200 OK`

#### 5. Mark All Notifications As Read
- **Method**: `PUT`
- **URL**: `http://localhost:8080/api/notifications/read-all?userId=CUST-1001`
- **Headers**: `Authorization: Bearer <JWT_TOKEN>`
- **Expected Status**: `200 OK`

#### 6. Delete Notification
- **Method**: `DELETE`
- **URL**: `http://localhost:8080/api/notifications/{id}`
- **Headers**: `Authorization: Bearer <JWT_TOKEN>`
- **Expected Status**: `200 OK`
