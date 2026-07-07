# Backend Architecture

## Framework

The backend will be built with Java and Spring Boot.

## Build Tool

Maven will be used to manage backend dependencies and build commands.

The main Maven file will be:

```text
backend/pom.xml
```

## Planned Backend Packages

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

Planned controllers:

- AuthController
- CustomerController
- EnquiryController
- QuotationController
- OrderController
- ProductController
- InvoiceController
- ReportController
- UserController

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

## Entities

Planned entities:

- User
- Customer
- Product
- Enquiry
- EnquiryItem
- Quotation
- QuotationItem
- Order
- OrderItem
- Invoice
- Message

## Security

Spring Security will be used for authentication and role-based access control.

Planned roles:

- CUSTOMER
- ADMIN
- STAFF

Public pages will not require authentication. Customer and admin APIs will require login.

## Testing

Backend tests will use:

- JUnit
- Mockito

Tests should cover service logic, role-based access rules, and important business flow behavior.
