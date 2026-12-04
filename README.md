[Uploading README.md…]()
# Dream Shops — E-Commerce REST API

A backend REST API for an online shop, built with **Java, Spring Boot, Spring Data JPA, Spring Security, JWT, and MySQL**. The project covers the main e-commerce flow: users authenticate, browse products, manage a cart, and place orders. Administrative product operations are protected by role-based authorization.

> This repository contains the backend API. It does not include a web or mobile frontend.

## Features

- User registration and login
- Stateless authentication using JSON Web Tokens (JWT)
- Role-based authorization for product administration (`ROLE_ADMIN`)
- Product catalog: listing, lookup, filtering, and product count queries
- Product categories: create, read, update, and delete
- Shopping cart creation and retrieval
- Add, update, and remove cart items; calculate cart totals
- Checkout and order creation, order details, and user order history
- Product inventory adjustment during checkout
- Product image upload, download, update, and deletion
- DTO-based API responses and service/repository separation
- Centralized access-denied response for authorization failures

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Application runtime |
| Spring Boot | Application configuration and REST API |
| Spring Web MVC | HTTP endpoints |
| Spring Data JPA / Hibernate | Persistence and ORM |
| MySQL | Relational database |
| Spring Security | Authentication and authorization |
| JWT (JJWT) | Stateless access tokens |
| BCrypt | Password hashing |
| Maven | Build and dependency management |
| Lombok | Reduce boilerplate |
| ModelMapper | Entity-to-DTO mapping |

## Architecture

The application follows a layered structure:

```text
controller/       REST endpoints
service/          Business logic
repository/       Spring Data JPA repositories
entity/           JPA entities and relationships
dto/              Response DTOs
request/           Request models
response/          Standard API response models
security/          Spring Security and JWT components
exceptions/        Application exceptions and exception handling
data/              Optional development data initialization
```

## Getting Started

### Prerequisites

- JDK 21
- MySQL 8 or a compatible MySQL server
- Git

### 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd dream-shops
```

### 2. Create the database

Create a database in MySQL:

```sql
CREATE DATABASE dream_shops_db;
```

### 3. Configure environment variables

The application reads database credentials and the JWT signing key from environment variables. **Do not commit real credentials or signing keys.**

Required variables:

| Variable | Description | Example / Default |
|---|---|---|
| `DB_PASSWORD` | MySQL password | Required |
| `DB_USERNAME` | MySQL username | `root` |
| `DB_URL` | JDBC connection URL | `jdbc:mysql://localhost:3306/dream_shops_db` |
| `JWT_SECRET` | Base64-encoded HMAC secret (at least 32 decoded bytes for HS256) | Required; generate a private value |
| `JWT_EXPIRATION_MS` | Token lifetime in milliseconds | `3600000` (1 hour) |
| `DEMO_PASSWORD` | Optional password used for local seeded demo accounts | Unset by default |

For **Windows PowerShell**, set the variables in the terminal before starting the app. Generate a fresh Base64 key:

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your-local-mysql-password"
$env:JWT_SECRET = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
$env:JWT_EXPIRATION_MS = "3600000"
# Optional: enable the development demo users created by DataInitializer
$env:DEMO_PASSWORD = "use-a-strong-local-demo-password"
```

For IntelliJ IDEA, add the same variables to **Run/Debug Configuration → Environment variables**.

### 4. Run the application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS / Linux:

```bash
./mvnw spring-boot:run
```

The API runs at `http://localhost:8080`, with the base API prefix `/api/v1`.

> `spring.jpa.hibernate.ddl-auto` defaults to `update` for local development. Choose an appropriate migration strategy and database configuration before deploying to production.

## Authentication

1. Register a user using `POST /api/v1/users/add`.
2. Log in using `POST /api/v1/auth/login`.
3. Copy the returned JWT.
4. For protected requests, send it as:

```http
Authorization: Bearer <JWT>
```

The development initializer creates roles `ROLE_USER` and `ROLE_ADMIN`. If the optional `DEMO_PASSWORD` is configured, it also creates demo accounts `user1@gmail.com` through `user5@gmail.com` and `admin1@gmail.com` through `admin5@gmail.com`, all using that configured password. These are **development-only accounts**; never enable or use them in production.

Product create, update, and delete operations require the `ROLE_ADMIN` authority. A user without the required role receives HTTP `403 Forbidden` and a JSON message explaining that permission is denied.

## API Overview

All endpoints use the `/api/v1` prefix. The table below reflects the controller mappings in this repository.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/login` | Authenticate and receive a JWT |
| POST | `/users/add` | Register a user |
| GET | `/users/{userId}/user` | Get user details |
| PUT | `/users/{userId}/update` | Update a user |
| DELETE | `/users/{userId}/delete` | Delete a user |
| GET | `/products/all` | List products |
| GET | `/products/product/{productId}/product` | Get a product by ID |
| POST | `/products/add` | Add a product (**Admin**) |
| PUT | `/products/product/{productId}/update` | Update a product (**Admin**) |
| DELETE | `/products/product/{productId}/delete` | Delete a product (**Admin**) |
| GET | `/products/products/by/brand-and-name?brandName=...&productName=...` | Search by brand and product name |
| GET | `/products/products/by/category-and-brand?category=...&brand=...` | Search by category and brand |
| GET | `/products/products/{name}/products` | Search products by name |
| GET | `/products/product/by-brand?brand=...` | Search by brand |
| GET | `/products/product/{category}/all/products` | Search by category |
| GET | `/products/product/count/by-brand/and-name?brand=...&name=...` | Count matching products |
| GET | `/categories/all` | List categories |
| POST | `/categories/add` | Create a category |
| GET | `/categories/category/{id}/category` | Get category by ID |
| GET | `/categories/category/{name}/category` | Get category by name |
| PUT | `/categories/category/{id}/update` | Update a category |
| DELETE | `/categories/category/{id}/delete` | Delete a category |
| POST | `/cartItems/item/add?productId=...&quantity=...` | Add item to authenticated user's cart |
| DELETE | `/cartItems/cart/{cartId}/item/{itemId}/remove` | Remove a cart item |
| PUT | `/cartItems/cart/{cartId}/item/{itemId}/update?quantity=...` | Update item quantity |
| GET | `/carts/{cartId}/my-cart` | Get cart details |
| GET | `/carts/{cartId}/cart/total-price` | Get cart total |
| DELETE | `/carts/{cartId}/clear` | Clear cart contents |
| POST | `/orders/order?userId=...` | Place an order |
| GET | `/orders/{orderId}/order` | Get an order |
| GET | `/orders/user/{userId}/orders` | Get a user's orders |
| POST | `/images/upload?productId=...` | Upload product image(s) (`multipart/form-data`, field `files`) |
| GET | `/images/image/download/{ImageId}` | Download an image |
| PUT | `/images/image/{imageId}/update` | Update an image |
| DELETE | `/images/image/{imageId}/delete` | Delete an image |

For endpoints with request bodies, send JSON matching the corresponding request class in `src/main/java/.../request`. Image upload uses multipart form data.

## Example Login Request

```http
POST http://localhost:8080/api/v1/auth/login
Content-Type: application/json
```

```json
{
  "email": "your-email@example.com",
  "password": "your-password"
}
```

Use the token returned in the response as a Bearer token for authenticated requests.

## Project Status / Notes

- This is a learning and portfolio project demonstrating backend development concepts and REST API design.
- The API currently identifies some cart and order operations using IDs supplied in the request. Before production use, add ownership checks so users can only access their own carts and orders.
- Review authorization for category, image, user-management, and order endpoints before deploying; not every administrative operation is currently guarded by a role annotation.
- Use database migrations, request validation, automated tests, and production-safe secrets/configuration before deployment.

## License

No license has been added yet. Add a license file if you want others to reuse, modify, or distribute this project under defined terms.
