# 07 - Database Documentation

## Database

The database is MySQL. The backend uses Spring Data JPA to communicate with it. Flyway SQL migrations create and update the schema.

## Config Files

- `backend/mjav-api/src/main/resources/application.properties`
- `backend/mjav-api/src/main/resources/application-prod.properties`
- `backend/mjav-api/.env.example`

## Migration Files

| File | Purpose |
|---|---|
| `V1__initial_schema.sql` | Creates main tables |
| `V2__add_workflow_detail_tables.sql` | Adds line-item/history detail tables when needed |
| `V3__add_password_reset_tokens.sql` | Adds reset token table |
| `V4__add_user_account_status.sql` | Adds `account_status` to users |
| `V5__add_workflow_foreign_keys.sql` | Adds workflow foreign keys |

## Tables

| Table | Entity | Purpose |
|---|---|---|
| `users` | `User` | Login accounts |
| `customers` | `Customer` | Customer company profile |
| `products` | `Product` | Rubber band products |
| `enquiries` | `Enquiry` | Enquiry records |
| `enquiry_product_items` | `EnquiryProductItem` | Multiple products per enquiry |
| `quotations` | `Quotation` | Quotation records |
| `quotation_line_items` | `QuotationLineItem` | Quotation product lines |
| `customer_orders` | `CustomerOrder` | Order records |
| `order_line_items` | `OrderLineItem` | Order product lines |
| `order_status_history` | `OrderStatusHistory` | Order timeline |
| `invoices` | `Invoice` | Invoice records |
| `invoice_line_items` | `InvoiceLineItem` | Invoice product lines |
| `support_messages` | `SupportMessage` | Customer/admin messages |
| `password_reset_tokens` | `PasswordResetToken` | Password reset token hashes |

## Relationship Diagram

```mermaid
erDiagram
    users ||--o| customers : "has"
    users ||--o{ password_reset_tokens : "requests"
    customers ||--o{ enquiries : "creates"
    enquiries ||--o{ enquiry_product_items : "contains"
    customers ||--o{ quotations : "receives"
    enquiries ||--o{ quotations : "can produce"
    quotations ||--o{ quotation_line_items : "contains"
    quotations ||--o{ customer_orders : "can create"
    customers ||--o{ customer_orders : "places"
    customer_orders ||--o{ order_line_items : "contains"
    customer_orders ||--o{ order_status_history : "tracks"
    customer_orders ||--o{ invoices : "can create"
    customers ||--o{ invoices : "receives"
    invoices ||--o{ invoice_line_items : "contains"
    customers ||--o{ support_messages : "sends"
```

## Important Table Notes

### users

Stores `full_name`, unique `email`, BCrypt `password` hash, `role`, `active`, `account_status`, and `created_at`.

### products

Stores `product_name`, unique `slug`, `description`, `available_colors`, `available_sizes`, `best_for`, `image_url`, `active`, and `created_at`.

### password_reset_tokens

Stores a token hash, not the raw token. Also stores expiry and used time.

## Backup Example

```powershell
mysqldump -u mjav_app -p mjav_rubber_band_company > mjav_backup.sql
```

## Restore Example

```powershell
mysql -u mjav_app -p mjav_rubber_band_company < mjav_backup.sql
```
