# Full Flow Test Checklist

Use this checklist before larger commits, demos, or AWS deployment preparation.

## Local Test Accounts

These accounts are created when local user seeding is enabled.

```text
Admin email: admin@mjav.ca
Admin password: use the local admin seed password from your environment variables

Customer email: buyer@test.com
Customer password: use the local customer seed password from your environment variables
```

## Start The Project

1. Start MySQL.
2. Run the local development startup script:

```powershell
cd D:\Portfolio\MJAV\rubber-band-company
scripts\start-local-dev.cmd
```

3. Keep both backend and frontend terminal windows open.
4. Open the website:

```text
http://localhost:4200
```

## 1. Public Website Flow

- [ ] Home page loads without login.
- [ ] Header navigation works: Home, About Us, Products, Enquiry, Contact Us.
- [ ] Products page loads at `/products`.
- [ ] Product search works.
- [ ] Product sorting works.
- [ ] Download Catalogue downloads a PDF.
- [ ] Product detail page opens from a product card.
- [ ] Enquiry page opens at `/enquiry`.
- [ ] Contact page opens at `/contact-us`.

## 2. Public Enquiry Submission

Submit a new enquiry with test data:

```text
Full name: Flow Test Buyer
Company name: Flow Test Wholesale Ltd
Email: flowtest@example.com
Phone: 4165550199
Company type: Wholesaler
Product: Natural Rubber Band
Color: Natural
Size: Large
Quantity: 2 tons
Message: Please share wholesale pricing and delivery timeline.
```

- [ ] Required field validation works.
- [ ] Multiple product requirement section works.
- [ ] Enquiry submits successfully.
- [ ] Success message appears.

## 3. Admin Login And Enquiry Review

Login:

```text
http://localhost:4200/login
```

- [ ] Admin can log in with `admin@mjav.ca`.
- [ ] Admin is redirected to `/admin/dashboard`.
- [ ] Admin can open `/admin/enquiries`.
- [ ] The submitted public enquiry appears.
- [ ] Admin can review the enquiry details.
- [ ] Enquiry status actions work.
- [ ] Admin can link or identify customer information.

## 4. Admin Quotation Flow

- [ ] Admin can open `/admin/quotations`.
- [ ] Admin can create a quotation from an enquiry or manually.
- [ ] Quotation number is generated or accepted.
- [ ] Customer ID is selected correctly.
- [ ] Product, quantity, currency, amount, and notes are saved.
- [ ] Quotation appears in the admin quotation list.
- [ ] Quotation status can be updated.

## 5. Customer Login And Quotation Review

Logout from admin, then login as customer:

```text
Customer email: buyer@test.com
Customer password: use the local customer seed password from your environment variables
```

- [ ] Customer is redirected to `/customer/dashboard`.
- [ ] Customer can open `/customer/profile`.
- [ ] Customer sees only their own profile.
- [ ] Customer can open `/customer/enquiries`.
- [ ] Customer can open `/customer/quotations`.
- [ ] Customer sees only their own quotations.
- [ ] Customer cannot open `/admin/dashboard`.

## 6. Order Flow

- [ ] Customer can view order history at `/customer/orders`.
- [ ] Admin can open `/admin/orders`.
- [ ] Admin can create or update an order from an accepted quotation.
- [ ] Order status can be updated.
- [ ] Order status history is visible.
- [ ] Customer sees the updated order in their portal.

## 7. Invoice Flow

- [ ] Admin can open `/admin/invoices`.
- [ ] Admin can create an invoice from an order.
- [ ] Invoice appears in admin invoice list.
- [ ] Invoice status can be updated.
- [ ] Admin can download invoice PDF.
- [ ] Customer can open `/customer/invoices`.
- [ ] Customer sees only their own invoices.
- [ ] Customer can download or view invoice PDF.

## 8. Support Message Flow

- [ ] Customer can open `/customer/support`.
- [ ] Customer can submit a support message.
- [ ] Admin can open `/admin/support`.
- [ ] Admin can view the customer message.
- [ ] Admin can update message status.

## 9. Security Checks

- [ ] Public pages work without login.
- [ ] Customer routes require customer login.
- [ ] Admin routes require admin login.
- [ ] Customer account cannot access admin pages.
- [ ] Logout clears access.
- [ ] Invalid login shows a clear error.

## 10. Final Result

Use this section after testing:

```text
Date tested:
Tester:
Backend status:
Frontend status:
Passed items:
Failed items:
Notes:
```
