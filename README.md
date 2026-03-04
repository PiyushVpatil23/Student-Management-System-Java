# Enterprise-Level E-Commerce Backend System

Spring Boot backend implementing enterprise-ready e-commerce APIs with secure JWT authentication, role-based authorization, cart and order processing, payment simulation, email notifications, exception handling, and pageable API design.

## Tech Stack
- Java 17
- Spring Boot 3
- Spring Security + JWT
- Spring Data JPA / Hibernate
- MySQL
- REST APIs
- Swagger OpenAPI
- Docker-ready structure (optional)

## Features
- User registration and login with JWT token issuance
- Role-based access control (`ROLE_ADMIN`, `ROLE_USER`)
- Product management APIs (admin protected)
- Cart APIs for authenticated users
- Order placement with stock validation
- Payment simulation workflow with order logs
- Email notification service for order confirmation
- Global exception handling with consistent JSON errors
- Pagination and sorting for product and order listing
- Layered architecture (`controller`, `service`, `repository`, `entity`, `security`)

## API Groups
- `/api/auth` - register/login
- `/api/products` - listing + admin CRUD
- `/api/cart` - cart operations
- `/api/orders` - order placement and history

## Running Locally
```bash
mvn spring-boot:run
```

### Swagger UI
- `http://localhost:8080/swagger-ui.html`

## Default Notes
- Configure MySQL and credentials in `src/main/resources/application.yml`.
- JWT secret is base64 encoded and can be replaced for production.
- Mail sending gracefully falls back to logs when SMTP server is unavailable.
