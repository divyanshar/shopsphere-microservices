# ShopSphere — Product Service

Spring Boot microservice providing product catalogue management for ShopSphere.

## Stack
- Java 25 · Spring Boot 4.1.2
- Spring MVC · Spring Data MongoDB
- Jakarta Bean Validation · Spring Boot Actuator · Maven

## Run locally
Prerequisites: Java 25 and MongoDB.

Start MongoDB, then run:

```bash
./mvnw spring-boot:run
```

Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

The service defaults to port `8081`. Configure the MongoDB connection using `MONGODB_URI` (default: `mongodb://localhost:27017/shopsphere_products`) and the port using `SERVER_PORT`.

## REST API
Base URL: `/api/v1/products`

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/` | Create a product |
| GET | `/` | List products |
| GET | `/{id}` | Fetch a product |
| PUT | `/{id}` | Update a product |
| DELETE | `/{id}` | Delete a product |
| GET | `/search` | Filter, sort and paginate products |

### Create request

```json
{
  "name": "Mechanical Keyboard",
  "description": "Hot-swappable mechanical keyboard",
  "category": "Accessories",
  "price": 79.99,
  "stock": 25
}
```

### Search example

`GET /api/v1/products/search?name=keyboard&category=Accessories&minPrice=20&maxPrice=150&page=0&size=10&sortBy=price&direction=asc`

Supported sort fields: `name`, `price`, `createdAt`, `updatedAt`, `stock`. Page size is capped at 100.

## Health
Actuator health endpoint: `/actuator/health`.

## Tests

```bash
./mvnw test
```

Product IDs are UUID strings. Request payloads are validated, and API errors use a consistent JSON structure.
