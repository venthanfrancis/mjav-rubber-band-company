# Frontend Architecture

## Framework

The frontend is built with Angular.

## Main Areas

The Angular application is organized into these main areas:

- Public website
- Authentication pages
- Customer portal
- Admin panel
- Shared layouts
- Core services
- Route guards

## Public Website

Public pages are available without login.

Current public pages:

- Home
- About Us
- Products
- Product Detail
- Enquiry
- Contact Us

## Authentication

The login page calls the Spring Boot backend authentication API.

Current flow:

- User enters email and password.
- Angular sends the request to `POST /api/auth/login`.
- Spring Boot validates the password with BCrypt.
- Angular stores the returned user details in local storage.
- Route guards use the stored role to protect customer and admin areas.

## Customer Portal

The customer portal is protected by role-based routing.

Customer pages:

- Dashboard
- My Profile
- My Enquiries
- My Quotations
- My Orders
- My Invoices
- Messages / Support

## Admin Panel

The admin panel is protected by role-based routing.

Admin pages:

- Dashboard
- Customer Management
- Enquiry Management
- Quotation Management
- Order Management
- Product Management
- Invoice Management
- Reports
- User Management

## Routing Approach

The application uses Angular routes to separate:

- Public routes
- Auth routes
- Customer routes
- Admin routes

Route guards are used to protect customer and admin pages.

## API Integration

Frontend services call the Spring Boot backend using relative `/api/...` URLs. During local development, Angular uses `proxy.conf.json` to forward API calls to `http://localhost:8080`.

The authentication interceptor attaches the JWT token to protected API requests.

Shared API error handling is centralized in:

```text
frontend/mjav-website/src/app/core/utils/api-error.ts
```

## Future Frontend Improvements

- Add stronger form validation.
- Add lazy loading for admin and customer sections.
- Improve accessibility and keyboard navigation.
- Add the production Angular build to CI after verifying the project with Node.js 22 LTS.
