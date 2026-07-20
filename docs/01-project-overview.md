# 01 - Project Overview

## Beginner Explanation

MJAV Rubber Band Manufacture is a B2B website. B2B means business-to-business. This website is meant for wholesale customers, distributors, packaging companies, and industrial buyers who buy rubber bands in bulk quantities.

The project has three main areas:

| Area | Who uses it | Purpose |
|---|---|---|
| Public website | Anyone | Read company information, view products, send enquiries |
| Customer portal | Approved customers | View profile, enquiries, quotations, orders, invoices, support messages |
| Admin panel | Admin and staff users | Manage customers, enquiries, quotations, orders, invoices, products, reports, users |

## Business Problem Solved

A wholesale rubber band business needs more than a simple brochure website. It needs a system to collect bulk enquiries, approve customer accounts, create quotations, track orders, issue invoices, and let each customer see only their own business history.

## Actual User Roles Found

The backend has these roles in `backend/mjav-api/src/main/java/com/mjav/rubberband/enums/UserRole.java`:

- `CUSTOMER`
- `ADMIN`
- `STAFF`

There is no stored `PUBLIC`, `DEALER`, or `DISTRIBUTOR` role in the current code. Public visitors are simply users who are not logged in.

## Features That Are Built

- Public Home, About Us, Products, Product Detail, Industries, Enquiry, and Contact Us pages.
- Product list, product detail, product search, sorting, and downloadable catalogue PDF.
- Customer registration with `PENDING` account status.
- Admin account approval and rejection.
- Login with JWT token.
- Password reset token flow.
- Customer portal pages for profile, enquiries, quotations, orders, invoices, and support.
- Admin pages for customers, enquiries, quotations, orders, products, invoices, support, reports, users, and account approvals.
- MySQL schema with Flyway migrations.
- Backend unit tests with JUnit and Mockito.
- Docker files and AWS deployment documentation.
- Deployment package script that creates frontend and backend ZIP files.

## Features That Are Partial or Missing

| Feature | Status | Explanation |
|---|---|---|
| Real AWS hosting | Not deployed from this repo | AWS runbook exists, but AWS resources are not created in code. |
| Real email sending | Partially built | Spring Mail code exists. Production SMTP/SES must be configured. |
| Product categories | Missing | No category entity/table/controller found. |
| File/specification upload | Missing | No upload endpoint or file storage integration found. |
| Dealer/distributor accounts | Missing | Only customer/admin/staff roles exist. |
| CRM/ERP integration | Missing | No external CRM/ERP API integration found. |
| Inventory management | Missing | No inventory entity/table found. |
| Frontend automated tests | Partial | Angular testing packages exist, but current verified test coverage is backend-focused. |

## Main Customer Journey

1. Visitor browses public product pages.
2. Visitor submits an enquiry or creates an account.
3. A new registered customer is saved as `PENDING`.
4. Admin approves the account.
5. Customer logs in.
6. Customer views their own enquiries, quotations, orders, invoices, and support messages.

## Main Admin Journey

1. Admin logs in.
2. Admin reviews pending accounts.
3. Admin reviews enquiries.
4. Admin links or creates customers.
5. Admin creates quotations.
6. Admin creates orders.
7. Admin creates invoices.
8. Admin reviews reports and support messages.

## Architecture Diagram

```mermaid
flowchart LR
    Browser["User Browser"] --> Angular["Angular Frontend"]
    Angular --> Api["Spring Boot REST API"]
    Api --> Security["Spring Security + JWT"]
    Api --> MySQL["MySQL Database"]
    Api --> Mail["Spring Mail / SMTP"]
    Api --> Pdf["OpenPDF PDF Generation"]
    Flyway["Flyway Migrations"] --> MySQL
    CI["GitHub Actions CI"] --> Checks["TypeScript + Maven Tests"]
```

## Technical Explanation

The frontend is an Angular single-page application. It calls backend endpoints using relative URLs such as `/api/products`. The backend is a Spring Boot REST API. It uses Spring Security and JWT tokens for protected customer/admin pages. MySQL stores the business data. Flyway applies schema migrations. OpenPDF generates catalogue and invoice PDF files. Spring Mail supports forgot-password and account approval emails when SMTP is configured.
