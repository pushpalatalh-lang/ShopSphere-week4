# 🛍️ ShopSphere

A Spring Boot REST API for products, stock and orders, hardened with **request validation**, a **global JSON error handler**, **JUnit + Mockito tests** and **Swagger UI docs**. It also ships with a colorful dashboard so you can use and demo it from the browser.

## Tech stack
Java 17 · Spring Boot 3.2 · Spring Data JPA · H2 (in-memory) · Bean Validation · springdoc-openapi · JUnit 5 · Mockito

## Prerequisites
- JDK 17 or newer (`java -version`)
- Maven 3.8+ (`mvn -version`)

No database setup is needed: H2 runs in memory and sample products are added on startup.

## Setup and run
```bash
git clone <your-repo-url>
cd shopsphere
mvn spring-boot:run
```

| What | URL |
|---|---|
| Dashboard (colorful UI) | http://localhost:8080/ |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| OpenAPI JSON | http://localhost:8080/v3/api-docs |
| H2 console | http://localhost:8080/h2-console (JDBC URL `jdbc:h2:mem:shopsphere`, user `sa`, empty password) |

## Run the tests
```bash
mvn test
```
Runs 13 tests: 7 service tests with Mockito (`OrderServiceTest`), 5 controller tests that check the 400 and 404 JSON errors, and 1 context-load test.

## API endpoints and example requests

| Method | Path | Purpose |
|---|---|---|
| POST | `/products` | Create a product |
| GET | `/products` | List products |
| GET | `/products/{id}` | Get one product |
| GET | `/products/{id}/stock` | Get current stock |
| POST | `/orders` | Place an order (reduces stock) |
| GET | `/orders` | List orders |
| GET | `/orders/{id}` | Get one order |
| PATCH | `/orders/{id}/cancel` | Cancel a pending order and restore stock |

```bash
# Create a product
curl -X POST localhost:8080/products -H "Content-Type: application/json" \
  -d '{"name":"Desk Lamp","description":"LED, dimmable","price":799.00,"stock":15}'

# List products / get one / get stock
curl localhost:8080/products
curl localhost:8080/products/1
curl localhost:8080/products/1/stock

# Place an order
curl -X POST localhost:8080/orders -H "Content-Type: application/json" \
  -d '{"productId":1,"quantity":2,"customerName":"Asha"}'

# List orders / get one
curl localhost:8080/orders
curl localhost:8080/orders/1

# Cancel an order (restores stock)
curl -X PATCH localhost:8080/orders/1/cancel
```

## Error handling
All errors come back as clean JSON, never a stack trace.

**Invalid request, `400`**
```bash
curl -X POST localhost:8080/products -H "Content-Type: application/json" -d '{"name":"","price":-5,"stock":-1}'
```
```json
{
  "timestamp": "2026-12-02T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/products",
  "fieldErrors": {
    "name": "Product name must not be empty",
    "price": "Price must be greater than 0",
    "stock": "Stock cannot be negative"
  }
}
```

**Missing resource, `404`**: `curl localhost:8080/products/9999`
```json
{ "status": 404, "error": "Not Found", "message": "Product with id 9999 was not found", "path": "/products/9999" }
```

Insufficient stock and cancelling a non-pending order also return `400`.

## Project structure
```
src/main/java/com/shopsphere
├── config/        OpenAPI config + sample data seeder
├── controller/    ProductController, OrderController
├── dto/           CreateProductRequest, PlaceOrderRequest (validation lives here)
├── exception/     custom exceptions + GlobalExceptionHandler (@RestControllerAdvice)
├── model/         Product, Order, OrderStatus (JPA entities)
├── repository/    Spring Data repositories
└── service/       ProductService, OrderService (business rules, @Transactional)
src/main/resources/static/index.html   dashboard UI
src/test/java/...                      JUnit + Mockito + MockMvc tests
```

## Design notes
- Validation annotations (`@NotNull`, `@Positive`, `@NotEmpty`) sit on request DTOs, not on JPA entities, so API rules and database rules stay separate.
- `placeOrder` and `cancelOrder` are each a single `@Transactional` method, so stock and order status never get out of sync.
