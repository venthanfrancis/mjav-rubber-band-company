# 23 - Feature Audit

| Feature | Status | Frontend available | Backend available | Database available | Security implemented | Testing available | Relevant files | Notes |
|---|---|---|---|---|---|---|---|---|
| Public product catalogue | Complete | Yes | Yes | Yes | Public | Yes backend | `products.ts`, `ProductController`, `Product` | Product list/detail works through API |
| Product categories | Missing | No separate page | No | No | N/A | No | None found | Product fields exist, category entity does not |
| Product details | Complete | Yes | Yes | Yes | Public | Yes backend | `product-detail`, `ProductController` | Uses slug |
| Search/sort | Partially complete | Yes | Yes | Yes | Public | Partial | `ProductService` | Search/sort exist; advanced filters missing |
| Customer registration | Complete | Yes | Yes | Yes | Public create, admin approve | Yes backend | `register`, `RegistrationController` | Saves pending customer |
| Admin approval | Complete | Yes | Yes | Yes | Admin only | Yes backend | `account-approvals`, `AdminAccountApprovalController` | Approve/reject pending users |
| Login/logout | Complete | Yes | Yes | Yes | JWT/roles | Yes backend | `login`, `AuthController`, `AuthService` | Logout removes localStorage |
| Password reset | Complete/needs SMTP | Yes | Yes | Yes | Token hash/expiry | Yes backend | `forgot-password`, `reset-password`, `PasswordResetService` | Email requires production SMTP |
| Email verification | Missing | No | No | No | No | No | None found | Not same as approval email |
| Role-based access | Complete | Yes | Yes | Yes | Yes | Yes backend | guards, `SecurityConfig` | CUSTOMER/ADMIN/STAFF |
| Customer dashboard | Complete | Yes | Yes | Yes | Customer only | Partial | customer pages/services | Uses customer APIs |
| Admin dashboard | Complete | Yes | Yes | Yes | Admin/staff | Partial | admin pages/services | Basic dashboard |
| Product management | Complete | Yes | Yes | Yes | Admin only | Partial | `product-management`, `AdminProductController` | No image upload |
| Customer management | Complete | Yes | Yes | Yes | Admin/staff | Partial | `customer-management`, `AdminCustomerController` | Update/status/history |
| Bulk enquiry request | Complete | Yes | Yes | Yes | Public/customer | Yes backend | enquiry pages/controllers | Supports multiple product items |
| Enquiry management | Complete | Yes | Yes | Yes | Admin/staff | Yes backend | `AdminEnquiryController` | Status/link/convert |
| Quotation management | Complete | Yes | Yes | Yes | Admin/staff/customer view | Yes backend | quotation files | Creates quotes/line items |
| Order management/history | Complete | Yes | Yes | Yes | Role-based | Yes backend | order files | Customer sees own orders |
| Invoice management | Complete | Yes | Yes | Yes | Role-based | Yes backend | invoice files | PDF download exists |
| Downloadable catalogue | Complete | Yes | Yes | No separate table | Public | Yes backend | `ProductCataloguePdfService` | Generated from products |
| Support messages | Complete | Yes | Yes | Yes | Role-based | Yes backend | support files | Customer/admin support flow |
| Reports | Partial | Yes | Yes | Yes | Admin/staff | Yes backend | reports files | Basic reports, not full analytics |
| Inventory | Missing | No | No | No | N/A | No | None found | Future feature |
| File uploads | Missing | No | No | No | N/A | No | None found | Future feature |
| CRM/ERP integration | Missing | No | No | No | N/A | No | None found | Future feature |
