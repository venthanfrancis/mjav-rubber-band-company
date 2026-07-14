# Backend Architecture

## Framework

The backend is built with Java and Spring Boot.

## Build Tool

Maven is used to manage backend dependencies and build commands.

The main Maven file will be:

```text
backend/mjav-api/pom.xml
```

## Backend Packages

```text
controller
service
repository
entity
dto
security
exception
config
```

## Controllers

Controllers will expose REST API endpoints for the Angular frontend.

Main controllers:

- AuthController
- CustomerController
- EnquiryController
- ProductController
- AdminCustomerController
- AdminEnquiryController
- AdminProductController
- AdminUserController
- AdminSupportMessageController
- HealthController

## Services

Services will contain business logic.

Examples:

- Create enquiry
- Link enquiry to customer
- Create quotation
- Confirm order
- Generate invoice
- Restrict customer access to own records

## Repositories

Repositories will use Spring Data JPA to communicate with MySQL.

## Database Migrations

Flyway manages database schema changes.

Migration files are stored in:

```text
backend/mjav-api/src/main/resources/db/migration
```

Hibernate is configured with `ddl-auto=validate`, so the application validates the schema instead of creating or changing tables automatically.

## Entities

Main entities:

- User
- Customer
- Product
- Enquiry
- EnquiryProductItem
- Quotation
- QuotationLineItem
- CustomerOrder
- OrderLineItem
- OrderStatusHistory
- Invoice
- InvoiceLineItem
- SupportMessage

## Security

Spring Security is used for authentication and role-based access control.

Planned roles:

- CUSTOMER
- ADMIN
- STAFF

Public APIs do not require authentication. Customer and admin APIs require login and role-based authorization.

## Testing

Backend tests will use:

- JUnit
- Mockito

Tests should cover service logic, role-based access rules, and important business flow behavior.
