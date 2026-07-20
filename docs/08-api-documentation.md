# 08 - API Documentation

## API Meaning

An API endpoint is a backend URL that the frontend calls.

Example:

```text
POST /api/auth/login
```

## Public Endpoints

| Method | URL | Purpose |
|---|---|---|
| GET | `/api/health` | Simple health check |
| GET | `/actuator/health` | Spring Boot health |
| POST | `/api/auth/login` | Login |
| POST | `/api/auth/register` | Register customer |
| POST | `/api/auth/forgot-password` | Request password reset |
| POST | `/api/auth/reset-password` | Complete password reset |
| GET | `/api/products` | Product list |
| GET | `/api/products/catalogue.pdf` | Catalogue PDF |
| GET | `/api/products/{slug}` | Product detail |
| POST | `/api/enquiries` | Public enquiry |

## Customer Endpoints

These require `CUSTOMER` role.

| Method | URL | Purpose |
|---|---|---|
| GET | `/api/customers/me` | My profile |
| PUT | `/api/customers/me` | Update profile |
| GET | `/api/customers/me/enquiries` | My enquiries |
| POST | `/api/customers/me/enquiries` | Create enquiry |
| GET | `/api/customers/me/quotations` | My quotations |
| POST | `/api/customers/me/quotations/{quotationId}/confirm` | Confirm quotation |
| GET | `/api/customers/me/orders` | My orders |
| GET | `/api/customers/me/invoices` | My invoices |
| GET | `/api/customers/me/invoices/{invoiceId}/pdf` | Download invoice |
| GET | `/api/customers/me/messages` | My support messages |
| POST | `/api/customers/me/messages` | Create support message |

## Admin Endpoints

These use `/api/admin/...`. Most allow `ADMIN` and `STAFF`. Account approvals, product management, and user management are admin-only in `SecurityConfig.java`.

| URL area | Purpose |
|---|---|
| `/api/admin/customers` | Customer management |
| `/api/admin/account-approvals` | Pending account approval |
| `/api/admin/enquiries` | Enquiry management |
| `/api/admin/quotations` | Quotation management |
| `/api/admin/orders` | Order management |
| `/api/admin/products` | Product management |
| `/api/admin/invoices` | Invoice management |
| `/api/admin/support-messages` | Support management |
| `/api/admin/reports` | Reports |
| `/api/admin/users` | User management |

## Example Login Request

```bash
curl -X POST http://localhost:8080/api/auth/login ^
  -H "Content-Type: application/json" ^
  -d "{\"email\":\"user@example.com\",\"password\":\"example-password\"}"
```

## Example Authenticated Request

```bash
curl http://localhost:8080/api/customers/me ^
  -H "Authorization: Bearer jwt-token-value"
```

## Swagger/OpenAPI

Swagger/OpenAPI is not currently installed. No Springdoc dependency was found in `pom.xml`.
