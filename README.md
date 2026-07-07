# MJAV Rubber Band Company

MJAV Rubber Band Company is a full-stack B2B wholesale rubber band management project. The application is designed for wholesalers, distributors, packaging businesses, industrial buyers, and manufacturing units that purchase rubber bands in bulk quantities.

## Project Status

The Angular frontend is currently implemented. The Spring Boot backend, MySQL database, authentication integration, and AWS deployment will be added in upcoming phases.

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

## Temporary Login Accounts

```text
Customer:
Email: customer@mjav.ca
Password: Password@123

Admin:
Email: admin@mjav.ca
Password: Password@123

Staff:
Email: staff@mjav.ca
Password: Password@123
```

## Documentation

Project documentation is available in the `docs/` folder.

## Future Improvements

- Spring Boot REST API
- MySQL database integration
- Backend authentication and authorization
- Customer-specific data access
- Admin quotation and order workflow
- AWS deployment
- Backend unit tests with JUnit and Mockito
