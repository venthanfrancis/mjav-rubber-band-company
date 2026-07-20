# 24 - File-by-File Code Guide

This guide explains the important manually written files in the MJAV project. It does not explain generated files, compiled files, `node_modules`, build output, or dependency source code.

Beginner explanation: a real full-stack project is split into many files so each file has one job. The frontend files control what users see. The backend files control business rules, security, APIs, and database access. The database migration files create and update tables.

## Frontend Root Files

| File | Purpose | Important flow | Safe changes | Risk |
|---|---|---|---|---|
| `frontend/mjav-website/package.json` | Lists frontend dependencies and npm scripts | `npm start` runs Angular dev server | Add scripts or dependencies carefully | Wrong dependency versions can break builds |
| `frontend/mjav-website/angular.json` | Angular project build configuration | Tells Angular where source, assets, and styles are | Usually leave alone | Wrong build paths can break production build |
| `frontend/mjav-website/proxy.conf.json` | Local API proxy | Sends `/api/...` calls from port `4200` to backend port `8080` | Change backend local URL if needed | Wrong proxy causes API connection errors |
| `frontend/mjav-website/src/main.ts` | Frontend starting point | Boots Angular app | Rarely edit | Wrong bootstrap breaks whole UI |
| `frontend/mjav-website/src/styles.css` | Global CSS | Shared visual rules across website | Update design tokens and shared layout | Large global changes can affect many pages |

## Angular Application Shell

| File | Purpose | Main pieces | Calls | Called by |
|---|---|---|---|---|
| `frontend/mjav-website/src/app/app.ts` | Root Angular component | Main application shell | Router outlet through template | Angular bootstrap |
| `frontend/mjav-website/src/app/app.html` | Root template | Displays routed pages | Angular router | `app.ts` |
| `frontend/mjav-website/src/app/app.routes.ts` | All frontend routes | Public, auth, customer, admin, wildcard routes | Guards and page components | Angular router |
| `frontend/mjav-website/src/app/app.css` | Root styling | App-level styling | Browser CSS | `app.html` |

Common change: add a new page by importing its component into `app.routes.ts` and adding a route.

Risk: if route guards are wrong, customers may see admin pages or users may be blocked from valid pages.

## Layout Components

| File group | Purpose | Important behavior |
|---|---|---|
| `layouts/public-layout/*` | Wraps public website pages | Shows shared public header/footer around home, about, products, industries, enquiry, contact |
| `layouts/customer-layout/*` | Wraps customer portal pages | Shows customer navigation and logout |
| `layouts/admin-layout/*` | Wraps admin panel pages | Shows admin navigation, back-to-website link, logout |

Beginner note: a layout is like a reusable page frame. The content changes inside it, but the menu stays consistent.

## Public Website Components

| File group | Purpose | Data source | Main user action |
|---|---|---|---|
| `home/*` | Public home page | Mostly static content and image assets | Navigate to products/enquiry |
| `about/*` | Company introduction | Static content | Learn about wholesale focus |
| `industries/*` | Industries served | Static content | Learn target buyers |
| `contact/*` | Contact information page | Static content | Find contact route |
| `products/*` | Product listing page | `ProductService` | Search/sort products, open product detail, download catalogue |
| `product-detail/*` | Product detail page | `ProductService.getProductBySlug` | View product details and go to enquiry |
| `features/public/pages/enquiry/*` | Public bulk enquiry form | `EnquiryService` | Submit company and product requirement |
| `header/*` | Public navigation header | Route state/auth state | Navigate public website or login |
| `footer/*` | Public footer | Static links | Navigate important pages |

## Authentication Pages

| File group | Purpose | API used | Saves data |
|---|---|---|---|
| `features/auth/pages/login/*` | User login | `AuthService.login` -> `POST /api/auth/login` | Login response in `localStorage` |
| `features/auth/pages/register/*` | Customer account creation | `AuthService.register` -> `POST /api/auth/register` | Backend saves pending user/customer |
| `features/auth/pages/forgot-password/*` | Request reset email | `AuthService.forgotPassword` -> `POST /api/auth/forgot-password` | Backend saves reset token hash |
| `features/auth/pages/reset-password/*` | Set new password | `AuthService.resetPassword` -> `POST /api/auth/reset-password` | Backend updates password hash |
| `features/auth/pages/unauthorized/*` | Access denied page | None | No |
| `features/auth/pages/not-found/*` | 404 page | None | No |

Important variables: login and registration forms hold user-entered email, password, company, name, and phone fields.

Risk: never store plain passwords in frontend state longer than needed, and never place passwords in URLs.

## Customer Portal Pages

| File group | Purpose | API flow | Data isolation rule |
|---|---|---|---|
| `features/customer/pages/customer-dashboard/*` | Customer summary | `CustomerService` calls `/api/customers/me...` | Logged-in customer only |
| `features/customer/pages/my-profile/*` | Customer profile | `GET/PUT /api/customers/me` | Customer can update own profile only |
| `features/customer/pages/my-enquiries/*` | Customer enquiry list/create | `/api/customers/me/enquiries` | Own enquiries only |
| `features/customer/pages/my-quotations/*` | Customer quotations | `/api/customers/me/quotations` | Own quotations only |
| `features/customer/pages/my-orders/*` | Customer orders | `/api/customers/me/orders` | Own orders only |
| `features/customer/pages/my-invoices/*` | Customer invoices/PDF | `/api/customers/me/invoices` | Own invoices only |
| `features/customer/pages/support-messages/*` | Support messages | `/api/customers/me/messages` | Own support messages only |

Technical explanation: the frontend does not send a customer id for these pages. The backend uses the JWT token to identify the logged-in user and then fetches that user's customer record.

## Admin Panel Pages

| File group | Purpose | API flow | Role |
|---|---|---|---|
| `features/admin/pages/admin-dashboard/*` | Admin summary | Admin service calls | `ADMIN` or `STAFF` |
| `features/admin/pages/account-approvals/*` | Pending customer approvals | `/api/admin/account-approvals/...` | `ADMIN` only |
| `features/admin/pages/customer-management/*` | Manage customers | `/api/admin/customers` | `ADMIN` or `STAFF` |
| `features/admin/pages/enquiry-management/*` | Review enquiries | `/api/admin/enquiries` | `ADMIN` or `STAFF` |
| `features/admin/pages/quotation-management/*` | Create/update quotations | `/api/admin/quotations` | `ADMIN` or `STAFF` |
| `features/admin/pages/order-management/*` | Create/update orders | `/api/admin/orders` | `ADMIN` or `STAFF` |
| `features/admin/pages/invoice-management/*` | Create/update invoices, PDFs | `/api/admin/invoices` | `ADMIN` or `STAFF` |
| `features/admin/pages/product-management/*` | Create/update products | `/api/admin/products` | `ADMIN` only |
| `features/admin/pages/support-management/*` | Manage support messages | `/api/admin/support-messages` | `ADMIN` or `STAFF` |
| `features/admin/pages/reports/*` | Reports | `/api/admin/reports` | `ADMIN` or `STAFF` |
| `features/admin/pages/user-management/*` | Manage users | `/api/admin/users` | `ADMIN` only |

Risk: admin pages must be protected in both Angular and Spring Security. Frontend guards improve user experience, but backend authorization is the real protection.

## Frontend Services and Utilities

| File | Purpose | Important methods | Backend endpoints |
|---|---|---|---|
| `core/services/auth.ts` | Login, logout, register, password reset, current user | `login`, `register`, `forgotPassword`, `resetPassword`, `logout` | `/api/auth/...` |
| `core/services/product.ts` | Product catalogue access | `getProducts`, `getProductBySlug`, `getCatalogueUrl` | `/api/products...` |
| `core/services/enquiry.ts` | Public enquiry submission | `createEnquiry` | `/api/enquiries` |
| `core/services/customer.ts` | Customer portal data | profile, enquiries, quotations, orders, invoices, messages | `/api/customers/me...` |
| `core/services/admin.ts` | Admin portal data | customers, enquiries, quotations, orders, products, invoices, support, reports, users | `/api/admin/...` |
| `core/utils/api-error.ts` | Converts API errors into readable messages | error extraction helpers | Used by pages/services |

## Guards and Interceptor

| File | Purpose | What it checks |
|---|---|---|
| `core/guards/auth-guard.ts` | Blocks pages when user is not logged in | Login state |
| `core/guards/guest-guard.ts` | Keeps logged-in users away from guest-only pages | Login state |
| `core/guards/role-guard.ts` | Checks allowed role for route | `CUSTOMER`, `ADMIN`, `STAFF` |
| `core/interceptors/auth-interceptor.ts` | Adds JWT to API calls | `Authorization: Bearer <token>` |

Common mistake: protecting only Angular routes is not enough. A user can still call APIs directly, so backend security is required.

## Backend Entry and Configuration

| File | Purpose | Important behavior |
|---|---|---|
| `backend/mjav-api/pom.xml` | Maven dependencies and build config | Defines Spring Boot, JPA, Security, Mail, Flyway, MySQL, JWT, OpenPDF, tests |
| `MjavApiApplication.java` | Starts Spring Boot app | Runs embedded server |
| `application.properties` | Development configuration | DB URL, Flyway, JWT, mail, CORS defaults |
| `application-prod.properties` | Production configuration | Reads production values from environment variables |
| `config/LocalDataSeeder.java` | Optional local test data | Creates seed users/products when enabled |

## Backend Controllers

Controllers receive HTTP requests. They should stay thin: validate request, call service, return response.

| Controller | Endpoint group | Purpose |
|---|---|---|
| `AuthController.java` | `/api/auth/login` | Login |
| `RegistrationController.java` | `/api/auth/register` | Customer registration |
| `PasswordResetController.java` | `/api/auth/forgot-password`, `/api/auth/reset-password` | Password reset |
| `ProductController.java` | `/api/products` | Public products and catalogue PDF |
| `EnquiryController.java` | `/api/enquiries` | Public enquiry submission |
| `CustomerController.java` | `/api/customers/me...` | Customer portal APIs |
| `AdminAccountApprovalController.java` | `/api/admin/account-approvals` | Approve/reject pending accounts |
| `AdminCustomerController.java` | `/api/admin/customers` | Customer management |
| `AdminEnquiryController.java` | `/api/admin/enquiries` | Enquiry management |
| `AdminQuotationController.java` | `/api/admin/quotations` | Quotation management |
| `AdminOrderController.java` | `/api/admin/orders` | Order management |
| `AdminInvoiceController.java` | `/api/admin/invoices` | Invoice management and PDF |
| `AdminProductController.java` | `/api/admin/products` | Product management |
| `AdminSupportMessageController.java` | `/api/admin/support-messages` | Support management |
| `AdminReportController.java` | `/api/admin/reports` | Reports |
| `AdminUserController.java` | `/api/admin/users` | User management |
| `HealthController.java` | `/api/health` | Simple health check |

## Backend Services

Services contain business logic.

| Service | Purpose | Uses |
|---|---|---|
| `AuthService.java` | Checks login credentials, account status, creates login response | `UserRepository`, `PasswordEncoder`, `JwtService` |
| `UserService.java` | User creation, role changes, status changes | `UserRepository`, `PasswordEncoder` |
| `CustomerService.java` | Customer profile and customer-owned data | customer/order/quotation/invoice repositories |
| `EnquiryService.java` | Creates and manages enquiries | `EnquiryRepository`, product item entities |
| `ProductService.java` | Product search/detail/admin management | `ProductRepository` |
| `QuotationService.java` | Quotation workflow | `QuotationRepository`, line items |
| `CustomerOrderService.java` | Order creation/status/history | `CustomerOrderRepository` |
| `InvoiceService.java` | Invoice workflow | `InvoiceRepository` |
| `InvoicePdfService.java` | Invoice PDF generation | OpenPDF |
| `ProductCataloguePdfService.java` | Product catalogue PDF generation | OpenPDF |
| `PasswordResetService.java` | Token creation, email, password update | `PasswordResetTokenRepository`, `UserRepository`, mail |
| `AccountApprovalEmailService.java` | Approval/rejection emails | Spring Mail |
| `SupportMessageService.java` | Customer/admin support messages | `SupportMessageRepository` |
| `AdminReportService.java` | Summary/detail reports | repositories |
| `CustomerHistoryService.java` | Customer history view | repositories |

## Backend Repositories

Repositories talk to MySQL through Spring Data JPA.

| Repository | Entity/table |
|---|---|
| `UserRepository.java` | `users` |
| `CustomerRepository.java` | `customers` |
| `ProductRepository.java` | `products` |
| `EnquiryRepository.java` | `enquiries` |
| `QuotationRepository.java` | `quotations` |
| `CustomerOrderRepository.java` | `customer_orders` |
| `InvoiceRepository.java` | `invoices` |
| `SupportMessageRepository.java` | `support_messages` |
| `PasswordResetTokenRepository.java` | `password_reset_tokens` |

## Backend Entities

Entities are Java classes mapped to database tables.

| Entity | Table | Business meaning |
|---|---|---|
| `User.java` | `users` | Login account, role, status, password hash |
| `Customer.java` | `customers` | Wholesale company/customer profile |
| `Product.java` | `products` | Product catalogue item |
| `Enquiry.java` | `enquiries` | Buyer request |
| `EnquiryProductItem.java` | `enquiry_product_items` | One requested product line inside an enquiry |
| `Quotation.java` | `quotations` | Price offer to customer |
| `QuotationLineItem.java` | `quotation_line_items` | One quoted line |
| `CustomerOrder.java` | `customer_orders` | Customer order |
| `OrderLineItem.java` | `order_line_items` | One order line |
| `OrderStatusHistory.java` | `order_status_history` | Order status audit trail |
| `Invoice.java` | `invoices` | Invoice record |
| `InvoiceLineItem.java` | `invoice_line_items` | One invoice line |
| `SupportMessage.java` | `support_messages` | Customer/admin support conversation item |
| `PasswordResetToken.java` | `password_reset_tokens` | Hashed reset token and expiry |

## DTOs

DTO means Data Transfer Object. DTO files define request and response shapes for APIs. They help avoid exposing raw database entities directly.

Important examples:

| DTO | Purpose |
|---|---|
| `LoginRequestDto.java` | Email/password login input |
| `LoginResponseDto.java` | Login output with token and user details |
| `RegisterCustomerRequestDto.java` | Public registration input |
| `RegistrationResponseDto.java` | Registration output message |
| `ForgotPasswordRequestDto.java` | Email input for reset |
| `ResetPasswordRequestDto.java` | Token and new password input |
| `ProductRequestDto.java` / `ProductResponseDto.java` | Product admin/public API data |
| `CreateEnquiryRequestDto.java` | Public enquiry form data |
| `CreateQuotationRequestDto.java` | Admin quotation input |
| `CreateOrderRequestDto.java` | Admin order input |
| `CreateInvoiceRequestDto.java` | Admin invoice input |
| `ApiErrorResponseDto.java` | Standard error response |

## Security Files

| File | Purpose |
|---|---|
| `security/SecurityConfig.java` | Defines public/protected endpoints, CORS, stateless JWT security, password encoder |
| `security/JwtService.java` | Creates and validates JWT tokens |
| `security/JwtAuthenticationFilter.java` | Reads `Authorization` header and authenticates request |
| `security/CustomUserDetailsService.java` | Loads users for Spring Security |

## Exception Files

| File | Purpose |
|---|---|
| `exception/GlobalExceptionHandler.java` | Converts Java exceptions into API error responses |
| `exception/BadRequestException.java` | Used for invalid request situations |
| `exception/NotFoundException.java` | Used when a requested record does not exist |
| `exception/UnauthorizedException.java` | Used for login/security failures |

## Database Migration Files

| File | Purpose |
|---|---|
| `V1__initial_schema.sql` | Creates initial core tables |
| `V2__add_workflow_detail_tables.sql` | Adds line-item/history tables |
| `V3__add_password_reset_tokens.sql` | Adds reset token table |
| `V4__add_user_account_status.sql` | Adds account approval status fields |
| `V5__add_workflow_foreign_keys.sql` | Adds/enforces workflow relationships |

Risk: changing an old migration after it has already run can break Flyway history. Add a new migration instead.

## Deployment and Script Files

| File | Purpose |
|---|---|
| `scripts/start-backend-local.cmd` | Starts backend locally with environment variables |
| `scripts/start-frontend-local.cmd` | Starts Angular frontend locally |
| `scripts/start-local-dev.cmd` | Starts local development workflow |
| `scripts/check-project.ps1` | Runs project checks |
| `scripts/package-deployment-artifacts.ps1` | Builds frontend/backend deployment package |
| `deployment/docker/docker-compose.mysql.yml` | Optional local MySQL container |
| `deployment/aws/README.md` | AWS deployment runbook |
| `.github/workflows/ci.yml` | GitHub Actions CI checks |

## How to Trace a Feature

Example: public enquiry submission.

1. User opens `/enquiry`.
2. Angular displays `features/public/pages/enquiry/enquiry.html`.
3. User fills the form.
4. `enquiry.ts` calls `EnquiryService`.
5. `EnquiryService` sends `POST /api/enquiries`.
6. `EnquiryController` receives the request.
7. `EnquiryService.java` validates and saves it.
8. `EnquiryRepository` writes to `enquiries` and `enquiry_product_items`.
9. Admin can later view it through `/admin/enquiries`.

```mermaid
sequenceDiagram
    participant User as Public user
    participant Angular as Angular enquiry page
    participant Api as EnquiryController
    participant Service as EnquiryService
    participant Db as MySQL
    User->>Angular: Fill enquiry form
    Angular->>Api: POST /api/enquiries
    Api->>Service: Create enquiry
    Service->>Db: Save enquiry and product items
    Db-->>Service: Saved records
    Service-->>Api: Response DTO
    Api-->>Angular: Created enquiry
    Angular-->>User: Success message
```

This diagram shows the normal request path from user action to database storage.

