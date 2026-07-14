# Security Notes

This project uses several security practices expected in a professional full-stack application.

## Authentication

Users log in through:

```text
POST /api/auth/login
```

Successful login returns a JWT token. The Angular frontend stores the login response and sends the token on protected API requests through the authentication interceptor.

## Password Storage

Passwords are not stored as plain text.

The backend uses BCrypt password hashing through Spring Security:

```text
BCryptPasswordEncoder
```

## Role-Based Access

Supported roles:

```text
CUSTOMER
ADMIN
STAFF
```

Public APIs allow unauthenticated access only where needed, such as products, login, health, and public enquiry submission.

Customer APIs require the `CUSTOMER` role.

Admin APIs require `ADMIN` or `STAFF`, with stricter admin-only protection for:

```text
/api/admin/users/**
/api/admin/products/**
```

## Customer Data Isolation

Customer portal APIs are designed so a customer can access only their own business records.

Important rule:

```text
Customer A must not see Customer B data.
```

This is enforced in service-layer logic and covered by backend tests.

## CORS

CORS is configured centrally in Spring Security.

Local default:

```text
http://localhost:4200
```

Production origins are configured through:

```text
MJAV_CORS_ALLOWED_ORIGINS
```

## Error Handling

The backend uses a global exception handler for safe API responses.

Unexpected runtime errors return a generic server error response instead of exposing stack traces or implementation details.

## Secrets

Secrets are provided through environment variables:

```text
MJAV_DB_PASSWORD
MJAV_JWT_SECRET
```

Production secrets should be stored in AWS environment configuration or AWS Secrets Manager, not in Git.

## Security Tests

Backend tests cover:

- Public endpoint access
- Customer-only routes
- Admin and staff route access
- Admin-only user and product management
- Customer record isolation
- Safe error response behavior
