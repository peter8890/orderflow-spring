# OrderFlow — نظام إدارة الطلبات والمخزون

Order and inventory management system built with **Spring Boot 3**, **Spring MVC + Thymeleaf**, **Spring Data JPA**,
**Spring Security** and **H2**. Arabic-first UI (RTL) with a dashboard, order workflow, stock alerts and customer ledger.

## Features

- **Dashboard** — revenue for the last 30 days with month-over-month change, daily revenue chart (Chart.js),
  order-status breakdown, latest orders and low-stock alerts.
- **Orders** — searchable, filterable list with status tabs and pagination; order details with line items,
  VAT (14%) and shipping totals; status workflow (pending → confirmed → shipped → delivered, or cancelled)
  enforced server-side.
- **New order** — dynamic item rows, live invoice summary, stock validation and automatic stock deduction.
- **Products & inventory** — stock levels against reorder thresholds, inventory value, low-stock filter, quick stock adjustment.
- **Customers** — order count, lifetime value and last order date per customer.
- **Security** — form login (Spring Security), BCrypt password hashing, CSRF protection on every mutating form.

## Tech stack

| Layer | Technology |
| --- | --- |
| Language | Java 17 |
| Framework | Spring Boot 3.3 (MVC, Data JPA, Security, Validation) |
| View | Thymeleaf + Bootstrap 5 RTL + Chart.js |
| Database | H2 (in-memory, seeded with demo data) |
| Build | Maven |

## Run

```bash
mvn spring-boot:run
# open http://localhost:8081
```

Login: `admin@orderflow.local` / `Admin@123` (configured in `src/main/resources/application.yml`).

The database is created on start and seeded with 12 products, 8 customers and 45 days of order history,
so the dashboard is populated immediately.

## Project structure

```
src/main/java/com/petergerges/orderflow
├── config      # security, admin properties, demo data seeder
├── domain      # Product, Customer, Order, OrderItem, OrderStatus
├── dto         # view models and form objects
├── repo        # Spring Data repositories (Specification based order search)
├── service     # dashboard aggregation, order workflow, stock updates
└── web         # MVC controllers
src/main/resources
├── templates   # Thymeleaf views (layout fragment + pages)
└── static      # css, fonts, bootstrap, chart.js
```

## Notes

- The demo uses H2 in-memory; switching to PostgreSQL only needs a datasource change plus the driver dependency.
- Money is handled with `BigDecimal`; totals are computed on the domain object, not in the template.
