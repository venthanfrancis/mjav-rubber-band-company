# 12 - Customer Features

## Customer Registration

Customers can create an account from `/register`. The backend saves the user as:

- Role: `CUSTOMER`
- Account status: `PENDING`

The customer cannot log in until an admin approves the account.

## Customer Login

Approved customers log in from `/login`. The backend checks:

1. Email exists.
2. Password matches BCrypt hash.
3. Account is active.
4. Account status is `APPROVED`.
5. Role is allowed.

## Customer Portal Pages

| Route | Purpose |
|---|---|
| `/customer/dashboard` | Customer summary |
| `/customer/profile` | Company/account details |
| `/customer/enquiries` | Customer enquiries |
| `/customer/quotations` | Customer quotations |
| `/customer/orders` | Customer orders |
| `/customer/invoices` | Customer invoices |
| `/customer/support` | Messages/support |

## Data Isolation

Customer APIs use `/api/customers/me...`. The backend identifies the logged-in user from JWT and returns that customer's data. This is important because Customer A should not see Customer B's data.

## Downloadable Catalogues

Public product catalogue PDF download exists through:

```text
GET /api/products/catalogue.pdf
```

## Potential Future Features

These are useful B2B features but are not fully implemented now:

- Saved/favorite products.
- Dealer/distributor-specific pricing.
- Online payment.
- Product specification file upload.
- Shipment tracking integration.
- Customer self-service password change while logged in.
- Email verification after registration.
