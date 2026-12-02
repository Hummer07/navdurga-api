# Navdurga Vastralaya - Billing API

Spring Boot 3 + PostgreSQL backend for the billing and stock app.

## What you need

- JDK 17 or newer
- Maven 3.9+ (or IntelliJ, which bundles it)
- PostgreSQL 14+ (the easy way is Docker, see below)

## Run

1. Start PostgreSQL. With Docker:

   ```bash
   docker compose up -d
   ```

   Without Docker, install PostgreSQL and create an empty database named `navdurga`.

2. Start the API:

   ```bash
   mvn spring-boot:run
   ```

   Flyway creates all tables on first start. The API is at http://localhost:8080.

Database settings can be changed with environment variables: `DB_URL`, `DB_USER`, `DB_PASSWORD`.
`CORS_ORIGINS` lists the frontend addresses allowed to call the API (default `http://localhost:4200`).

## Endpoints

| Method | Path | What it does |
|---|---|---|
| GET | `/api/categories` | List categories |
| POST | `/api/categories` | Add a category `{ "name": "Blouse" }` |
| GET | `/api/products` | List products with current stock |
| POST | `/api/products` | Add a product `{ name, categoryId, rate, openingStock, minStock }` |
| PATCH | `/api/products/{id}/rate` | Change rate `{ "rate": 1200 }` |
| POST | `/api/products/{id}/stock/add` | Stock received `{ "qty": 10, "note": "..." }` |
| PUT | `/api/products/{id}/stock` | Set exact count `{ "stockQty": 7 }` |
| GET | `/api/stock/movements?limit=100` | Stock history |
| POST | `/api/bills` | Save a bill and deduct stock |
| GET | `/api/bills?q=...&date=2026-12-02` | Search bills (newest first, max 200) |
| GET | `/api/bills/{id}` | One bill with its items |
| POST | `/api/bills/{id}/cancel` | Cancel a bill and return its stock |

Errors come back as `{ "message": "..." }` with status 400 (bad input), 404 (not found) or
409 (not enough stock, duplicate, already cancelled).

Example bill:

```json
{
  "date": "2026-12-02",
  "customerName": "Ramesh Kumar",
  "mobile": "9876543210",
  "address": "Fatehpur, Gaya",
  "paymentMode": "Cash",
  "discount": 100,
  "items": [
    { "productId": 1, "category": "Saree", "description": "Banarasi Silk Saree", "qty": 2, "rate": 2500 },
    { "productId": null, "category": "Dupatta", "description": "Custom item", "qty": 1, "rate": 300 }
  ]
}
```

## How stock stays correct

Saving a bill runs in one database transaction: it locks the product rows, checks stock,
saves the bill, deducts stock and writes a stock-history row. If anything fails, nothing is saved.
Two people billing the same item at the same moment cannot both sell the last piece.
Cancelling a bill reverses this the same way. The database also refuses negative stock as a last safety net.

## Not included yet

- **Login.** Anyone who can reach the API can use it. Keep it on your own computer or behind a
  private network until login is added.
- Automated tests.
