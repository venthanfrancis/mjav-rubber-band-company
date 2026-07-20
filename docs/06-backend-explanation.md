# 06 - Backend Explanation

## What the Backend Is

The backend is a Spring Boot Java application in `backend/mjav-api`. It receives requests from Angular, checks security, performs business logic, talks to MySQL, and returns JSON or PDF files.

## Startup File

```text
backend/mjav-api/src/main/java/com/mjav/rubberband/MjavApiApplication.java
```

## Layers

| Layer | Folder | Meaning |
|---|---|---|
| Controller | `controller/` | API endpoints |
| Service | `service/` | Business logic |
| Repository | `repository/` | Database access |
| Entity | `entity/` | Database table model |
| DTO | `dto/` | Request/response object |
| Security | `security/` | JWT and role checks |
| Exception | `exception/` | Error handling |

## Important Controllers

| Controller | URL area | Purpose |
|---|---|---|
| `AuthController` | `/api/auth/login` | Login |
| `RegistrationController` | `/api/auth/register` | Customer registration |
| `PasswordResetController` | `/api/auth/forgot-password`, `/api/auth/reset-password` | Password reset |
| `ProductController` | `/api/products` | Public product APIs |
| `EnquiryController` | `/api/enquiries` | Public enquiry API |
| `CustomerController` | `/api/customers/me...` | Customer portal APIs |
| `Admin*Controller` | `/api/admin/...` | Admin APIs |

## Important Services

| Service | Responsibility |
|---|---|
| `AuthService` | Login, password checking, account status, JWT response |
| `UserService` | User management and account approval |
| `PasswordResetService` | Reset token creation and password update |
| `AccountApprovalEmailService` | Approval/rejection email sending |
| `ProductService` | Product list/detail/admin management |
| `EnquiryService` | Enquiry creation and admin enquiry actions |
| `QuotationService` | Quotation creation/status |
| `CustomerOrderService` | Orders and quotation confirmation |
| `InvoiceService` | Invoice creation/status |
| `InvoicePdfService` | Invoice PDF generation |
| `ProductCataloguePdfService` | Catalogue PDF generation |
| `SupportMessageService` | Support messages |
| `AdminReportService` | Report counts/details |

## Request Flow

```mermaid
sequenceDiagram
    participant Browser
    participant Angular
    participant Controller
    participant Service
    participant Repository
    participant MySQL
    Browser->>Angular: User action
    Angular->>Controller: HTTP /api request
    Controller->>Service: Call business method
    Service->>Repository: Read/write data
    Repository->>MySQL: SQL through JPA
    MySQL-->>Repository: Result
    Repository-->>Service: Entity
    Service-->>Controller: DTO
    Controller-->>Angular: JSON/PDF response
```

## Security

Security rules are in:

```text
backend/mjav-api/src/main/java/com/mjav/rubberband/security/SecurityConfig.java
```

Confirmed by code:

- Public endpoints include login, register, password reset, products, catalogue PDF, public enquiries, health.
- Customer endpoints require `CUSTOMER`.
- Admin pages mostly require `ADMIN` or `STAFF`.
- Account approval, product management, and user management require `ADMIN`.

## Validation and Error Handling

DTOs use validation annotations such as `@NotBlank`, `@Email`, and size limits. `GlobalExceptionHandler` converts exceptions into API error responses.
