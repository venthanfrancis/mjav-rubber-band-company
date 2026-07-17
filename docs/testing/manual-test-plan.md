# Manual Test Plan

Use this checklist before larger commits, demos, or deployment preparation.

For a detailed step-by-step local business-flow test with demo credentials, use:

```text
docs/testing/full-flow-test-checklist.md
```

## Public Website

- Home page loads with header, product section, enquiry call-to-action, and footer.
- About page explains MJAV as a wholesale rubber band supplier.
- Products page lists all rubber band products.
- Product detail page opens for each product slug.
- Industries page loads correctly.
- Quality page loads correctly.
- Enquiry page allows multiple product requirements.
- Contact page loads correctly.
- Public users can view public pages without login.

## Authentication

- Valid admin user can log in and see the admin panel.
- Valid customer user can log in and see the customer portal.
- Invalid credentials show a clear error message.
- Inactive users cannot log in.
- Logout clears the session and returns the user to the public site.

## Customer Portal

- Customer dashboard loads after customer login.
- Customer can view only their own profile.
- Customer can view only their own enquiries.
- Customer can view only their own quotations.
- Customer can view only their own orders.
- Customer can view only their own invoices.
- Customer can send and view support messages.
- Customer cannot open admin routes.

## Admin Panel

- Admin dashboard loads after admin login.
- Admin can view all customers.
- Admin can manage enquiries.
- Admin can create and update quotations.
- Admin can create and update orders.
- Admin can create and update invoices.
- Admin can manage products.
- Admin can manage users.
- Admin can view reports.

## Business Flow

1. Public visitor submits an enquiry.
2. Admin reviews the enquiry.
3. Admin links the enquiry to an existing customer or creates a customer account.
4. Admin creates a quotation.
5. Customer logs in and views the quotation.
6. Customer confirms or accepts the order process.
7. Admin creates or updates the order.
8. Admin creates an invoice.
9. Customer views the enquiry, quotation, order, and invoice history.

## Security Checks

- Customer A cannot access Customer B records.
- Customer routes require `CUSTOMER` role.
- Admin routes require `ADMIN` or the correct staff role.
- User management is admin-only.
- Product management is admin-only.
- API errors do not expose stack traces or internal details.

## Responsive Checks

- Public pages work at mobile width.
- Enquiry product rows stack cleanly on mobile.
- Customer portal navigation works on mobile.
- Admin panel navigation works on tablet and desktop.
- Text does not overlap buttons, cards, or inputs.
