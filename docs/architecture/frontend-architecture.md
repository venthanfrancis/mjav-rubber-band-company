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

The current login flow uses temporary frontend authentication for development.

Current test users:

- `customer@mjav.ca`
- `admin@mjav.ca`
- `staff@mjav.ca`

The password for temporary frontend testing is:

- `Password@123`

This will be replaced later with backend authentication using Spring Boot Security.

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

## Future Frontend Improvements

- Connect authentication to Spring Boot APIs.
- Replace static page data with backend API responses.
- Add loading and error states.
- Add stronger form validation.
- Add lazy loading for admin and customer sections.
- Improve accessibility and keyboard navigation.
