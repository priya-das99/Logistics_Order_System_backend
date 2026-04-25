# Logistics Order System

A Spring Boot REST API for managing logistics orders with status tracking and history.

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 12+ (or use H2 for testing)

## Quick Start

### 1. Clone and Navigate
```bash
git clone <repository-url>
cd logistics-order-system
```

### 2. Database Setup

#### Option A: PostgreSQL (Recommended)
```bash
# Create database in PostgreSQL
createdb logistics_db

# Update credentials in src/main/resources/application-postgres.properties
spring.datasource.username=postgres
spring.datasource.password=your_password
```

#### Option B: H2 (In-Memory - No Setup Required)
```bash
# Change profile in src/main/resources/application.properties
spring.profiles.active=h2
```

### 3. Build and Run
```bash
# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

The application will start on `http://localhost:8080`

## API Documentation

### Base URL
```
http://localhost:8080/api/orders
```

### Interactive API Docs
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/api-docs`

---

## API Endpoints

### 1. Create Order
Creates a new order with initial status `CREATED`.

**Endpoint:** `POST /api/orders`

**Request Body:**
```json
{
  "customerName": "John Doe",
  "pickupAddress": "123 Main Street, New York, NY 10001",
  "deliveryAddress": "456 Oak Avenue, Brooklyn, NY 11201"
}
```

**Response:** `201 Created`
```json
{
  "id": 1,
  "orderNumber": "ORD-1",
  "customerName": "John Doe",
  "pickupAddress": "123 Main Street, New York, NY 10001",
  "deliveryAddress": "456 Oak Avenue, Brooklyn, NY 11201",
  "currentStatus": "CREATED",
  "createdAt": "2026-04-26T10:30:00",
  "updatedAt": "2026-04-26T10:30:00"
}
```

**Validation Rules:**
- `customerName`: Required, 2-100 characters
- `pickupAddress`: Required, max 500 characters
- `deliveryAddress`: Required, max 500 characters

---

### 2. Get Order by ID
Retrieves a single order by its ID.

**Endpoint:** `GET /api/orders/{id}`

**Example:** `GET /api/orders/1`

**Response:** `200 OK`
```json
{
  "id": 1,
  "orderNumber": "ORD-1",
  "customerName": "John Doe",
  "pickupAddress": "123 Main Street, New York, NY 10001",
  "deliveryAddress": "456 Oak Avenue, Brooklyn, NY 11201",
  "currentStatus": "PICKED_UP",
  "createdAt": "2026-04-26T10:30:00",
  "updatedAt": "2026-04-26T11:00:00"
}
```

**Error Response:** `404 Not Found`
```json
{
  "timestamp": "2026-04-26T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Order not found with id: 999",
  "path": "/api/orders/999"
}
```

---

### 3. Get All Orders
Retrieves all orders in the system.

**Endpoint:** `GET /api/orders`

**Response:** `200 OK`
```json
[
  {
    "id": 1,
    "orderNumber": "ORD-1",
    "customerName": "John Doe",
    "pickupAddress": "123 Main Street, New York, NY 10001",
    "deliveryAddress": "456 Oak Avenue, Brooklyn, NY 11201",
    "currentStatus": "DELIVERED",
    "createdAt": "2026-04-26T10:30:00",
    "updatedAt": "2026-04-26T15:00:00"
  },
  {
    "id": 2,
    "orderNumber": "ORD-2",
    "customerName": "Jane Smith",
    "pickupAddress": "789 Pine Road, Manhattan, NY 10002",
    "deliveryAddress": "321 Elm Street, Queens, NY 11101",
    "currentStatus": "IN_TRANSIT",
    "createdAt": "2026-04-26T11:00:00",
    "updatedAt": "2026-04-26T13:30:00"
  }
]
```

---

### 4. Update Order Status
Updates the status of an order with optional remarks.

**Endpoint:** `PUT /api/orders/{id}/status`

**Example:** `PUT /api/orders/1/status`

**Request Body:**
```json
{
  "status": "PICKED_UP",
  "remarks": "Package collected from sender at 11:00 AM"
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "orderNumber": "ORD-1",
  "customerName": "John Doe",
  "pickupAddress": "123 Main Street, New York, NY 10001",
  "deliveryAddress": "456 Oak Avenue, Brooklyn, NY 11201",
  "currentStatus": "PICKED_UP",
  "createdAt": "2026-04-26T10:30:00",
  "updatedAt": "2026-04-26T11:00:00"
}
```

**Valid Status Values:**
- `CREATED` - Order created
- `PICKED_UP` - Package picked up from sender
- `IN_TRANSIT` - Package in transit
- `OUT_FOR_DELIVERY` - Out for delivery
- `DELIVERED` - Successfully delivered
- `CANCELLED` - Order cancelled

**Status Transition Rules:**
```
CREATED → PICKED_UP or CANCELLED
PICKED_UP → IN_TRANSIT or CANCELLED
IN_TRANSIT → OUT_FOR_DELIVERY or CANCELLED
OUT_FOR_DELIVERY → DELIVERED or CANCELLED
DELIVERED → (terminal state)
CANCELLED → (terminal state)
```

**Error Response:** `409 Conflict` (Invalid transition)
```json
{
  "timestamp": "2026-04-26T12:00:00",
  "status": 409,
  "error": "Conflict",
  "message": "Invalid status transition from DELIVERED to PICKED_UP",
  "path": "/api/orders/1/status"
}
```

---

### 5. Get Order Status History
Retrieves the complete status history for an order, ordered by newest first.

**Endpoint:** `GET /api/orders/{id}/history`

**Example:** `GET /api/orders/1/history`

**Response:** `200 OK`
```json
[
  {
    "id": 5,
    "status": "DELIVERED",
    "timestamp": "2026-04-26T15:00:00",
    "remarks": "Package delivered successfully to recipient"
  },
  {
    "id": 4,
    "status": "OUT_FOR_DELIVERY",
    "timestamp": "2026-04-26T14:00:00",
    "remarks": "Out for delivery"
  },
  {
    "id": 3,
    "status": "IN_TRANSIT",
    "timestamp": "2026-04-26T12:30:00",
    "remarks": "Package in transit to destination"
  },
  {
    "id": 2,
    "status": "PICKED_UP",
    "timestamp": "2026-04-26T11:00:00",
    "remarks": "Package collected from sender at 11:00 AM"
  },
  {
    "id": 1,
    "status": "CREATED",
    "timestamp": "2026-04-26T10:30:00",
    "remarks": "Order created"
  }
]
```

---

## Example Usage with cURL

### Create an Order
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "John Doe",
    "pickupAddress": "123 Main Street, New York, NY 10001",
    "deliveryAddress": "456 Oak Avenue, Brooklyn, NY 11201"
  }'
```

### Get All Orders
```bash
curl http://localhost:8080/api/orders
```

### Get Order by ID
```bash
curl http://localhost:8080/api/orders/1
```

### Update Order Status
```bash
curl -X PUT http://localhost:8080/api/orders/1/status \
  -H "Content-Type: application/json" \
  -d '{
    "status": "PICKED_UP",
    "remarks": "Package collected from sender"
  }'
```

### Get Order History
```bash
curl http://localhost:8080/api/orders/1/history
```

---

## Testing

Run all tests:
```bash
./mvnw test
```

---

## Configuration

### Switch Database Profile
Edit `src/main/resources/application.properties`:
```properties
# Use H2 (in-memory)
spring.profiles.active=h2

# Use PostgreSQL
spring.profiles.active=postgres
```

### Change Server Port
Edit `src/main/resources/application.properties`:
```properties
server.port=8080
```

---

## Project Structure
```
src/main/java/com/logistics/order/
├── controller/       # REST API endpoints
├── service/          # Business logic
├── repository/       # Database access
├── model/            # Entity classes
├── dto/              # Request/Response objects
└── exception/        # Error handling
```

---

## Technologies Used
- Spring Boot 3.2.0
- Spring Data JPA
- PostgreSQL / H2 Database
- Maven
- Lombok
- SpringDoc OpenAPI (Swagger)
