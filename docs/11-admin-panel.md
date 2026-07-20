# 11 - Admin Panel

## Purpose

The admin panel is for internal MJAV users. It allows business users to manage the wholesale workflow.

## Admin Routes

| Route | Page | Purpose |
|---|---|---|
| `/admin/dashboard` | Admin dashboard | Summary view |
| `/admin/customers` | Customer management | View/update customers |
| `/admin/account-approvals` | Account approvals | Approve/reject pending customers |
| `/admin/enquiries` | Enquiry management | Review enquiries |
| `/admin/quotations` | Quotation management | Create/update quotations |
| `/admin/orders` | Order management | Create/update orders |
| `/admin/products` | Product management | Manage products |
| `/admin/invoices` | Invoice management | Create/update/download invoices |
| `/admin/support` | Support management | Manage support messages |
| `/admin/reports` | Reports | Business summary/detail reports |
| `/admin/users` | User management | Manage users and roles |

## Authorization

The admin layout requires `ADMIN` or `STAFF`. Some routes require `ADMIN` only:

- Account approvals.
- Product management.
- User management.

Backend security rules confirm this in `SecurityConfig.java`.

## Important Admin APIs

| Feature | API area |
|---|---|
| Customers | `/api/admin/customers` |
| Account approvals | `/api/admin/account-approvals` |
| Enquiries | `/api/admin/enquiries` |
| Quotations | `/api/admin/quotations` |
| Orders | `/api/admin/orders` |
| Products | `/api/admin/products` |
| Invoices | `/api/admin/invoices` |
| Support | `/api/admin/support-messages` |
| Reports | `/api/admin/reports` |
| Users | `/api/admin/users` |

## Missing or Partial Admin Features

| Feature | Status |
|---|---|
| Product categories | Missing as separate category module |
| Inventory management | Missing |
| Image upload management | Missing |
| CRM/ERP integration | Missing |
| Advanced analytics | Partial; basic reports exist |
| Export CSV | UI may mention exports, but confirm each export before presenting as complete |

## Security Considerations

- Customers must never access admin pages or admin APIs.
- Admin-only actions should stay protected on backend, not only frontend.
- Account approval must remain admin-only.
- Production admin passwords must be strong and not stored in Git.
