# ShopSphere — Product Service

A Spring Boot microservice for ShopSphere's product catalogue and inventory operations. It provides product CRUD, search and filtering, category discovery, stock adjustments, API documentation, and health monitoring.

## Tech stack

- **Language:** Java 25
- **Framework:** Spring Boot 4.1.2
- **Web:** Spring MVC
- **Persistence:** Spring Data MongoDB
- **Validation:** Jakarta Bean Validation
- **Observability:** Spring Boot Actuator, SLF4J, Logback
- **API documentation:** OpenAPI / Swagger UI
- **Build:** Maven
- **Containerization:** Docker and Docker Compose

## Getting started

### Prerequisites

- Java 25
- MongoDB 8 (or a compatible MongoDB deployment)
- Maven (optional; the repository includes Maven Wrapper)
- Docker Engine and Docker Compose (for the containerized setup)

### Run locally

Start MongoDB and then run the service from the repository root.

**Windows PowerShell**

```powershell
.\mvnw.cmd spring-boot:run
```

**Linux / macOS**

```bash
./mvnw spring-boot:run
```

The service listens on port `8081` by default and connects to `mongodb://localhost:27017/shopsphere_products`.

### Run with Docker Compose

```bash
docker compose up --build
```

This starts MongoDB and the Product Service. The MongoDB data is stored in the named `shopsphere-mongo-data` volume.

To stop the services:

```bash
docker compose down
```

To remove the persisted MongoDB volume as well (this deletes local database data):

```bash
docker compose down --volumes
```

## Configuration

The service supports environment-based configuration:

| Variable | Default | Description |
|---|---|---|
| `SERVER_PORT` | `8081` | HTTP server port |
| `MONGODB_URI` | `mongodb://localhost:27017/shopsphere_products` | MongoDB connection URI |
| `APP_LOG_LEVEL` | `INFO` | Application log level |
| `MONGO_LOG_LEVEL` | `INFO` | MongoTemplate log level |

Do not commit credentials or production connection strings. Supply sensitive configuration through your deployment environment or secret manager.

## REST API

Base URL: `/api/v1`

### Products

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/products` | Create a product |
| `GET` | `/products` | List products |
| `GET` | `/products/{id}` | Fetch a product by ID |
| `PUT` | `/products/{id}` | Update a product |
| `DELETE` | `/products/{id}` | Delete a product |
| `GET` | `/products/search` | Search, filter, sort and paginate products |

### Inventory

| Method | Endpoint | Purpose |
|---|---|---|
| `PATCH` | `/products/{id}/stock` | Adjust product stock |
| `GET` | `/products/low-stock?threshold=5` | Find products at or below a stock threshold |

Stock adjustment request:

```json
{
  "quantityDelta": -2
}
```

A positive `quantityDelta` adds stock; a negative value removes stock. A zero adjustment is rejected, and a decrement that would make stock negative is rejected.

### Categories

| Method | Endpoint | Purpose |
|---|---|---|
| `GET` | `/categories` | List distinct product categories |

### Example: create a product

```http
POST /api/v1/products
Content-Type: application/json
```

```json
{
  "name": "Mechanical Keyboard",
  "description": "Hot-swappable mechanical keyboard",
  "category": "Accessories",
  "price": 79.99,
  "stock": 25
}
```

### Example: search products

```http
GET /api/v1/products/search?name=keyboard&category=Accessories&minPrice=20&maxPrice=150&page=0&size=10&sortBy=price&direction=asc
```

Supported sort fields: `name`, `price`, `createdAt`, `updatedAt`, and `stock`. Page size is limited to 100.

## API documentation

When the service is running:

- Swagger UI: [http://localhost:8081/swagger-ui.html](http://localhost:8081/swagger-ui.html)
- OpenAPI JSON: [http://localhost:8081/v3/api-docs](http://localhost:8081/v3/api-docs)

## Health and monitoring

- Actuator health: `/actuator/health`
- Exposed Actuator endpoints: `health`, `info`, and `metrics`

Health details are restricted according to the Spring Boot Actuator configuration.

## Error handling

The API uses a consistent JSON error response. Common HTTP statuses include:

- `400 Bad Request` — invalid request data or query parameters
- `404 Not Found` — requested product does not exist
- `409 Conflict` — inventory adjustment would result in insufficient stock
- `500 Internal Server Error` — unexpected server-side failure

Product identifiers are UUID strings. Request payloads are validated before processing.

## Run tests

**Windows PowerShell**

```powershell
.\mvnw.cmd test
```

**Linux / macOS**

```bash
./mvnw test
```

## Project structure

```text
src/main/java/com/shopsphere/product_service/
├── category/       # Category discovery API
├── common/         # Shared API error handling
├── config/         # API documentation configuration
├── inventory/      # Stock adjustment operations
└── product/        # Product API, service, model and repository
```

---

ShopSphere Product Service — product catalogue and inventory foundation.
