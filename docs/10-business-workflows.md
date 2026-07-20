# 10 - Business Workflows

## Product Browsing

1. User opens `/products`.
2. Angular `ProductsComponent` calls `ProductService.getProducts()`.
3. Backend endpoint `GET /api/products` returns product data.
4. Products are loaded from the `products` table.
5. Angular displays product cards.

## Product Detail

1. User opens `/products/:slug`.
2. Angular reads the slug.
3. Angular calls `GET /api/products/{slug}`.
4. Backend returns one product.
5. Page shows colors, sizes, description, and best use.

## Public Enquiry Submission

```mermaid
sequenceDiagram
    participant Visitor
    participant EnquiryPage
    participant API
    participant Service
    participant DB
    Visitor->>EnquiryPage: Fill enquiry
    EnquiryPage->>API: POST /api/enquiries
    API->>Service: createEnquiry
    Service->>DB: Save enquiry + product items
    DB-->>Service: Saved record
    API-->>EnquiryPage: Response
```

Tables changed: `enquiries`, `enquiry_product_items`.

## Customer Registration and Approval

1. User submits `/register`.
2. Backend checks duplicate email.
3. Password is hashed with BCrypt.
4. User is saved as `CUSTOMER` and `PENDING`.
5. Admin views `/admin/account-approvals`.
6. Admin approves or rejects.
7. Approved customer can log in.

## Quotation to Order

1. Admin creates quotation.
2. Customer views quotation.
3. Customer confirms quotation.
4. Backend creates customer order.
5. Order status history is recorded.

## Order to Invoice

1. Admin creates invoice from order.
2. Invoice and invoice line items are saved.
3. Customer sees invoice.
4. PDF can be downloaded.

## Support Messages

1. Customer sends message.
2. Backend saves support message.
3. Admin views and updates status.

## Missing Workflows

- File uploads.
- Inventory management.
- CRM/ERP synchronization.
- Payment processing.
- Separate dealer/distributor workflow.
