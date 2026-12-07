<div align="center">

# SupplyTrack

### Inventory & Procurement Management System

A full-stack application for managing products, suppliers, warehouse stock, and purchase orders from one workspace.

<br/>

![React](https://img.shields.io/badge/Frontend-React_18-149ECA?style=flat-square&logo=react&logoColor=white)
![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Backend-Spring_Boot_3-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Database](https://img.shields.io/badge/Database-H2_%2F_MySQL-4479A1?style=flat-square&logo=mysql&logoColor=white)
![Build](https://img.shields.io/badge/Build-Maven_%7C_Vite-6C5CE7?style=flat-square)

</div>

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Application Preview](#application-preview)
- [Architecture](#architecture)
- [Technology Stack](#technology-stack)
- [Application Workflow](#application-workflow)
- [Project Structure](#project-structure)
- [Database Configuration](#database-configuration)
- [Getting Started](#getting-started)
- [REST API Reference](#rest-api-reference)
- [Validation and Error Handling](#validation-and-error-handling)
- [Testing](#testing)
- [Known Limitations](#known-limitations)

---

## Overview

**SupplyTrack** is a full-stack inventory and procurement management application built to help a business maintain product records, manage suppliers, monitor stock across multiple warehouses, and track purchase orders.

The application brings these operations together in one interface. Dashboard metrics are calculated from database records, while inventory changes and purchase-order receipts are handled by the backend.

### What it helps manage

| Area | Purpose |
|---|---|
| Products | Maintain product details, SKU, category, price, minimum stock, and supplier |
| Inventory | View stock by product and warehouse; record stock-in and stock-out adjustments |
| Suppliers | Maintain supplier and contact information |
| Purchase Orders | Create and track orders through their delivery lifecycle |
| Dashboard | Review stock levels, low-stock items, suppliers, orders, and recent activity |

---

## Features

<details open>
<summary><strong>Dashboard and monitoring</strong></summary>

- Product count and total available stock.
- Low-stock product count based on minimum stock levels.
- Supplier and purchase-order counts.
- Pending-order count.
- Low-stock alerts by warehouse.
- Recent inventory movement information.
- Stock overview across locations.

</details>

<details>
<summary><strong>Product management</strong></summary>

- Create, view, search, filter, update, and delete products.
- Store SKU, product name, category, unit price, and minimum stock.
- Optionally associate a product with a supplier.
- Add opening stock and assign it to a warehouse.
- Prevent duplicate SKUs.
- Protect products that are referenced by purchase-order history.

</details>

<details>
<summary><strong>Inventory management</strong></summary>

- View product quantities by warehouse.
- Record stock-in and stock-out adjustments.
- Prevent stock from becoming negative.
- Track inventory changes through stock-movement records.
- Display stock status as **In Stock**, **Low Stock**, or **Out of Stock**.

</details>

<details>
<summary><strong>Supplier management</strong></summary>

- Create, view, search, update, and delete supplier records.
- Store contact person, phone, email, and address.
- Keep supplier information linked to products and purchase orders.

</details>

<details>
<summary><strong>Purchase-order management</strong></summary>

- Create purchase orders with one or more product line items.
- Select a supplier, warehouse, expected date, and order status.
- Update Draft or Ordered purchase orders.
- Receive an Ordered purchase order into warehouse stock.
- Record stock movements when items are received.
- Prevent a purchase order from being received more than once.
- Retain received orders for audit history.

</details>

---

## Application Preview

The interface is organised around five workspace sections:

1. **Overview** — dashboard metrics, recent activity, and low-stock alerts.
2. **Products** — product catalogue and product details.
3. **Inventory** — stock levels and stock adjustments.
4. **Suppliers** — supplier records and contact details.
5. **Purchase Orders** — order creation, updates, and receiving.

---

## Architecture

The application uses a React frontend connected to a Spring Boot REST API. The backend separates request handling, business logic, and database access into layers.

```mermaid
flowchart TB
    U[User] --> FE[React Frontend]
    FE -->|HTTP / JSON| API[Spring Boot REST API]
    API --> C[Controllers]
    C --> S[Services]
    S --> R[Spring Data JPA Repositories]
    R --> ORM[Hibernate / JPA]
    ORM --> DB[(H2 Demo Database<br/>or MySQL)]
    DB --> ORM
    ORM --> R
    R --> S
    S --> C
    C -->|JSON response| FE
    FE --> U
```

### Backend request lifecycle

| Layer | Responsibility |
|---|---|
| Controller | Receives HTTP requests and routes them to the relevant service |
| Service | Applies application rules, validation-dependent operations, and transaction handling |
| Repository | Reads and writes entities through Spring Data JPA |
| Entity | Represents database records and relationships |
| DTO | Defines the request and response data exchanged through the API |

### Frontend communication

- React pages call functions from the service modules.
- The shared API client uses the browser Fetch API to send HTTP requests.
- During local development, Vite forwards `/api` requests to the Spring Boot server.
- The backend returns JSON responses.
- The frontend displays returned data and readable error messages.

---

## Application Workflow

### Purchase-order receiving workflow

```mermaid
flowchart TD
    A[Create purchase order] --> B[Choose supplier and products]
    B --> C[Set quantities and warehouse]
    C --> D[Save as Draft or Ordered]
    D --> E{Is the order Ordered?}
    E -- No --> F[Keep or update the order]
    E -- Yes --> G[Receive order]
    G --> H[Add received quantities to warehouse stock]
    H --> I[Create stock movement records]
    I --> J[Mark order as Received]
    J --> K[Dashboard reflects updated data]
```

Receiving an order is handled in a database transaction. The stock updates, movement records, and order status change are committed together. An order that is not in the **Ordered** state cannot be received, and a received order cannot be received again.

### Inventory status

| Status | Rule |
|---|---|
| Out of Stock | Available quantity is 0 or less |
| Low Stock | Available quantity is greater than 0 and less than or equal to the product's minimum stock |
| In Stock | Available quantity is greater than the product's minimum stock |

---

## Technology Stack

| Technology | Usage |
|---|---|
| React 18 | Builds the frontend interface |
| JavaScript | Frontend application logic |
| React Router | Handles frontend page navigation |
| Vite | Frontend development server and build tool |
| Java 21 | Main backend programming language |
| Spring Boot 3 | Backend application framework |
| Spring Web | REST API and HTTP request handling |
| Spring Data JPA | Repository and database access |
| Hibernate | JPA implementation and object-relational mapping |
| Jakarta Bean Validation | Validates incoming request data |
| H2 Database | In-memory database for the default demo profile |
| MySQL 8+ | Persistent database configuration |
| Maven | Backend dependency management and build |

---

## Project Structure

```text
SupplyTrack/
├── src/                              # React frontend
│   ├── components/                   # Shared UI components
│   ├── hooks/                        # Reusable React hooks
│   ├── layouts/                      # Application layout and navigation
│   ├── pages/                        # Dashboard and feature pages
│   │   ├── Dashboard.jsx
│   │   ├── Products.jsx
│   │   ├── Inventory.jsx
│   │   ├── Suppliers.jsx
│   │   └── PurchaseOrders.jsx
│   ├── services/                     # Frontend API service modules
│   ├── utils/                        # Formatting helpers
│   ├── App.jsx                       # Frontend routes
│   └── main.jsx                      # React entry point
│
├── backend/
│   ├── src/main/java/com/maestro/inventory/
│   │   ├── config/                   # CORS and demo data setup
│   │   ├── controller/               # REST controllers
│   │   ├── dto/                      # API request and response objects
│   │   ├── entity/                   # JPA entities
│   │   ├── exception/                # API exception handling
│   │   ├── repository/               # Spring Data repositories
│   │   ├── service/                  # Business logic
│   │   └── InventoryApplication.java # Spring Boot entry point
│   └── src/main/resources/
│       ├── application.properties
│       └── application-demo.properties
│
├── index.html
├── package.json
├── vite.config.js
└── README.md
```

---

## Database Configuration

The project includes **two database configurations**.

| Mode | Database | Details |
|---|---|---|
| Default demo mode | H2 | In-memory database; demo profile is enabled by default and sample records are seeded |
| Persistent mode | MySQL 8+ | Uses the MySQL connection configured in `application.properties` |

### Default demo mode — H2

The project sets `spring.profiles.default=demo`. When no active Spring profile is supplied, the demo profile uses an in-memory H2 database and loads sample suppliers, products, stock records, and purchase orders.

Start the backend normally to use this mode:

```bash
cd backend
mvn spring-boot:run
```

Because H2 is in-memory, its data is temporary and is reset when the application stops.

### Persistent mode — MySQL

To use MySQL instead:

1. Install and start MySQL 8 or later.
2. Create the database:

   ```sql
   CREATE DATABASE maestro_inventory;
   ```

3. Set the database credentials in the terminal. Do not commit real passwords.

   **PowerShell:**

   ```powershell
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "your_mysql_password"
   ```

   **macOS / Linux:**

   ```bash
   export DB_USERNAME=root
   export DB_PASSWORD='your_mysql_password'
   ```

4. Start Spring Boot with a non-demo active profile so the MySQL settings in `application.properties` are used:

   ```bash
   mvn spring-boot:run -Dspring-boot.run.profiles=mysql
   ```

The configured connection URL is:

```text
jdbc:mysql://localhost:3306/maestro_inventory
```

The JPA setting `spring.jpa.hibernate.ddl-auto=update` updates the local development schema based on the entity classes. For production use, use a reviewed database migration process and secure secret management.

---

## Getting Started

### Prerequisites

Install the following:

- JDK 21
- Maven 3.9+
- Node.js 20+
- npm
- MySQL 8+ only if using persistent MySQL mode

### 1. Clone the repository

```bash
git clone <your-repository-url>
cd <your-project-folder>
```

### 2. Start the backend

The default configuration uses the H2 demo profile:

```bash
cd backend
mvn clean test
mvn spring-boot:run
```

The backend starts at:

```text
http://localhost:8080
```

### 3. Start the frontend

Open a second terminal from the project root:

```bash
npm install
npm run dev
```

Vite starts the frontend at:

```text
http://localhost:5173
```

Open the displayed local URL in your browser. During development, Vite proxies `/api` requests to the backend at `http://localhost:8080`.

### 4. Create a production frontend build

From the project root:

```bash
npm run build
```

The generated frontend build is placed in `dist/`.

<details>
<summary><strong>Useful commands</strong></summary>

| Task | Command |
|---|---|
| Install frontend dependencies | `npm install` |
| Run frontend development server | `npm run dev` |
| Build frontend | `npm run build` |
| Run backend tests | `mvn -f backend/pom.xml test` |
| Start backend | `cd backend && mvn spring-boot:run` |
| Start backend with MySQL configuration | `cd backend && mvn spring-boot:run -Dspring-boot.run.profiles=mysql` |

</details>

---

## REST API Reference

Base URL:

```text
http://localhost:8080
```

### Dashboard

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/dashboard/summary` | Returns dashboard metrics, low-stock items, and recent activity |

### Products

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/products` | List products; supports optional `search` and `category` parameters |
| `GET` | `/api/products/{id}` | Get a product by ID |
| `POST` | `/api/products` | Create a product |
| `PUT` | `/api/products/{id}` | Update a product |
| `DELETE` | `/api/products/{id}` | Delete a product when it is not restricted by purchase-order history |

### Suppliers

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/suppliers` | List suppliers |
| `GET` | `/api/suppliers/{id}` | Get a supplier by ID |
| `POST` | `/api/suppliers` | Create a supplier |
| `PUT` | `/api/suppliers/{id}` | Update a supplier |
| `DELETE` | `/api/suppliers/{id}` | Delete a supplier when no database relationship prevents it |

### Inventory

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/inventory` | List inventory records by product and warehouse |
| `POST` | `/api/inventory/{id}/adjust` | Record a stock-in or stock-out adjustment |

Example adjustment request:

```json
{
  "type": "IN",
  "quantity": 5
}
```

Use `"OUT"` for a stock-out adjustment.

### Purchase Orders

| Method | Endpoint | Description |
|---|---|---|
| `GET` | `/api/purchase-orders` | List purchase orders |
| `GET` | `/api/purchase-orders/{id}` | Get a purchase order |
| `POST` | `/api/purchase-orders` | Create a purchase order |
| `PUT` | `/api/purchase-orders/{id}` | Update an editable purchase order |
| `POST` | `/api/purchase-orders/{id}/receive` | Receive an Ordered purchase order |
| `DELETE` | `/api/purchase-orders/{id}` | Delete an unreceived purchase order |

### Example purchase-order request

```json
{
  "supplierId": 1,
  "status": "ORDERED",
  "expectedDate": "2026-12-15",
  "warehouse": "Main Warehouse",
  "notes": "Deliver during business hours",
  "items": [
    {
      "productId": 1,
      "quantity": 12,
      "unitPrice": 850.00
    }
  ]
}
```

### Common HTTP response codes

| Code | Meaning |
|---|---|
| `200 OK` | Request completed successfully |
| `201 Created` | Resource created successfully |
| `204 No Content` | Resource deleted successfully |
| `400 Bad Request` | Request validation failed or input is invalid |
| `404 Not Found` | Requested resource does not exist |
| `409 Conflict` | Operation conflicts with existing data or business rules |

---

## Validation and Error Handling

- Incoming request DTOs use Jakarta Bean Validation.
- Duplicate product SKUs are rejected.
- Stock adjustments cannot reduce available stock below zero.
- Only Draft or Ordered purchase orders can be edited.
- Only Ordered purchase orders can be received.
- Received purchase orders cannot be received again or deleted.
- The backend maps common exceptions to readable JSON error responses.
- The frontend displays API and connectivity errors instead of silently replacing them with mock values.

---

## Testing

The backend includes a service-level test for purchase-order receiving behavior.

Run the backend tests:

```bash
mvn -f backend/pom.xml clean test
```

The test checks that receiving an Ordered purchase order updates inventory and marks the order as Received, and that an already received order cannot be received again.

Build the frontend:

```bash
npm run build
```

---

## Known Limitations

- **Authentication and authorization are not implemented.** The current application does not provide user login or role-based access control.
- The default H2 demo database is in-memory; its data does not persist after the application stops.
- MySQL mode requires a separately running MySQL server and valid credentials.
- The project uses Hibernate schema auto-update for local development. A production deployment should use controlled database migrations.
- The application should not be exposed as a production service until authentication, authorization, deployment security, and production database configuration are implemented.

---

<div align="center">

**SupplyTrack**  
*Inventory & Procurement Management System*

</div>
