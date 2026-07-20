# 05 - Frontend Explanation

## What the Frontend Is

The frontend is the Angular application in `frontend/mjav-website`. It is what the user sees in the browser.

## How It Starts

1. `src/main.ts` starts Angular.
2. `src/app/app.ts` is the root component.
3. `src/app/app.routes.ts` defines navigation.
4. Layouts decide whether the user sees public, customer, or admin screens.

## Routes

| URL | Purpose |
|---|---|
| `/home` | Public homepage |
| `/about-us` | Company page |
| `/products` | Product catalogue |
| `/products/:slug` | Product details |
| `/industries` | Industries served |
| `/enquiry` | Bulk enquiry form |
| `/contact-us` | Contact page |
| `/login` | Login |
| `/register` | Customer registration |
| `/forgot-password` | Forgot password |
| `/reset-password` | Set new password |
| `/customer/...` | Customer portal |
| `/admin/...` | Admin panel |

## Services

| Service | File | Backend calls |
|---|---|---|
| `AuthService` | `src/app/core/services/auth.ts` | `/api/auth/...` |
| `ProductService` | `src/app/core/services/product.ts` | `/api/products` |
| `EnquiryService` | `src/app/core/services/enquiry.ts` | `/api/enquiries` |
| `CustomerService` | `src/app/core/services/customer.ts` | `/api/customers/me...` |
| `AdminService` | `src/app/core/services/admin.ts` | `/api/admin/...` |

## Route Protection

- `auth-guard.ts`: blocks pages if user is not logged in.
- `role-guard.ts`: blocks pages if role is not allowed.
- `guest-guard.ts`: redirects logged-in users away from login/register pages.
- `auth-interceptor.ts`: adds `Authorization: Bearer <token>` to requests.

## Login Storage

After login, Angular stores the login response in browser `localStorage` using the key:

```text
mjav_logged_in_user
```

Security note: localStorage is simple but can be risky if cross-site scripting happens. Future production hardening could use secure HTTP-only cookies.

## Product Pages

`products.ts` calls `ProductService.getProducts()`. Current filters supported by the service:

- `search`
- `sort`

Color and size are shown inside each product rather than used as global filters.

## Forms

Angular reactive forms are used in:

- Login.
- Registration.
- Forgot password.
- Reset password.
- Enquiry.
- Customer support/profile forms.
- Admin management forms.

Forms validate required fields before calling APIs.

## Frontend Diagram

```mermaid
flowchart TD
    App["App Root"] --> Public["Public Layout"]
    App --> Auth["Auth Pages"]
    App --> Customer["Customer Layout"]
    App --> Admin["Admin Layout"]
    Public --> Products
    Public --> Enquiry
    Auth --> Login
    Auth --> Register
    Customer --> MyOrders
    Admin --> UserManagement
```

## How to Modify Safely

- Change text/design: edit component `.html` and `.css`.
- Change data from API: edit a service in `src/app/core/services`.
- Add a route: edit `app.routes.ts`.
- After changes, run:

```powershell
cd frontend/mjav-website
npm run typecheck
npm run build
```
