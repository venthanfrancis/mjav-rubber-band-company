# System Diagram

```mermaid
flowchart LR
  PublicUser["Public Visitor"] --> Angular["Angular Public Website"]
  CustomerUser["Customer"] --> CustomerPortal["Angular Customer Portal"]
  AdminUser["Admin / Staff"] --> AdminPanel["Angular Admin Panel"]

  Angular --> Api["Spring Boot REST API"]
  CustomerPortal --> Api
  AdminPanel --> Api

  Api --> Security["Spring Security + JWT"]
  Security --> Services["Business Services"]
  Services --> Repositories["Spring Data JPA Repositories"]
  Repositories --> MySQL["MySQL Database"]

  Flyway["Flyway Migrations"] --> MySQL
  Api --> Actuator["Actuator Health / Info"]

  CloudFront["CloudFront"] --> S3["S3 Frontend Hosting"]
  S3 --> Angular

  ElasticBeanstalk["Elastic Beanstalk / ECS"] --> Api
  RDS["Amazon RDS MySQL"] --> MySQL
  CloudWatch["CloudWatch Logs"] --> Api
```

## Main Request Flow

```mermaid
sequenceDiagram
  participant Visitor as Public Visitor
  participant Frontend as Angular Frontend
  participant API as Spring Boot API
  participant Admin as Admin Panel
  participant Customer as Customer Portal
  participant DB as MySQL

  Visitor->>Frontend: Submit enquiry
  Frontend->>API: POST /api/enquiries
  API->>DB: Save enquiry and product items
  Admin->>API: Review enquiry
  API->>DB: Link/create customer
  Admin->>API: Create quotation
  API->>DB: Save quotation
  Customer->>API: View quotation
  Admin->>API: Create order and invoice
  API->>DB: Save order and invoice history
  Customer->>API: View full history
```
