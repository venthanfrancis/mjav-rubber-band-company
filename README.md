# MJAV Rubber Band Company

MJAV Rubber Band Company is a full-stack B2B wholesale rubber band management project. The application is designed for wholesalers, distributors, packaging businesses, industrial buyers, and manufacturing units that purchase rubber bands in bulk quantities.

## Project Status

The Angular frontend, Spring Boot backend, MySQL database connection, enquiry workflow, customer conversion flow, and backend login API are currently implemented. JWT security, quotation management, order management, invoice management, testing coverage, and AWS deployment will be added in upcoming phases.

## Tech Stack

### Frontend
- Angular
- TypeScript
- HTML
- CSS
- Bootstrap
- Node.js
- npm

### Backend
- Java
- Spring Boot
- Maven
- Spring Security
- Spring Data JPA

### Database
- MySQL

### Testing
- JUnit
- Mockito

### Deployment
- AWS S3
- AWS CloudFront
- AWS Elastic Beanstalk
- Amazon RDS for MySQL
- Amazon CloudWatch

## Main Features

### Public Website
- Home
- About Us
- Products
- Product Details
- Enquiry
- Contact Us

### Customer Portal
- Dashboard
- My Profile
- My Enquiries
- My Quotations
- My Orders
- My Invoices
- Messages / Support

### Admin Panel
- Dashboard
- Customer Management
- Enquiry Management
- Quotation Management
- Order Management
- Product Management
- Invoice Management
- Reports
- User Management

## Business Flow

Visitor sends enquiry -> Admin reviews enquiry -> Admin creates or links customer account -> Admin sends quotation -> Customer logs in and views quotation -> Customer confirms order -> Admin updates order and invoice -> Customer views full history.

## Run Frontend Locally

Go to the Angular project folder:

```powershell
cd frontend/mjav-website
```

Install dependencies:

```powershell
npm install
```

Start Angular:

```powershell
npm.cmd start
```

Open:

```text
http://127.0.0.1:4200/home
```

## Login

The Angular login page now calls the Spring Boot backend login API:

```text
POST /api/auth/login
```

User passwords are stored as BCrypt hashes in MySQL. Local login users should be created through the backend/database setup flow, not hardcoded in the frontend.

## Documentation

Project documentation is available in the `docs/` folder.

## Future Improvements

- JWT authentication and authorization
- Customer-specific data access
- Admin quotation and order workflow
- AWS deployment
- Backend unit tests with JUnit and Mockito
