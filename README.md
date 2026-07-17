# MJAV Rubber Band Company

[![MJAV CI](https://github.com/VS-Studio-Hub/mjav-rubber-band-company/actions/workflows/ci.yml/badge.svg)](https://github.com/VS-Studio-Hub/mjav-rubber-band-company/actions/workflows/ci.yml)

MJAV Rubber Band Company is a full-stack B2B wholesale rubber band management project. The application is designed for wholesalers, distributors, packaging businesses, industrial buyers, and manufacturing units that purchase rubber bands in bulk quantities.

## Project Status

The Angular frontend, Spring Boot backend, MySQL database connection, JWT login, role-based routing, enquiry workflow, customer portal, admin workflows, quotation management, order management, invoice management, support messaging, JUnit/Mockito backend tests, Docker build files, GitHub Actions CI checks, and AWS deployment documentation are implemented. The project is locally prepared for AWS deployment; the actual AWS resources still need to be created and configured.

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
- Flyway

### Database
- MySQL

### Testing
- JUnit
- Mockito
- GitHub Actions CI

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
- Industries
- Quality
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

## Run Locally

Recommended Windows startup:

1. Start the local MySQL service.
2. Make sure the `mjav_rubber_band_company` database exists.
3. Run the local development startup script:

```powershell
cd D:\Portfolio\MJAV\rubber-band-company
scripts\start-local-dev.cmd
```

The script rebuilds the Spring Boot JAR, opens the backend in one terminal window, and opens the Angular frontend in another terminal window.
On this workstation, the frontend startup script automatically uses the portable Node.js 22 runtime from `D:\Portfolio\MJAV\.tools\node-v22` when it exists.

Open:

```text
Frontend: http://localhost:4200
Products: http://localhost:4200/products
Backend health: http://localhost:8080/api/health
```

Keep both generated terminal windows open while testing the website.

Database setup instructions are available in:

```text
database/README.md
```

## Run Frontend Locally

Use Node.js 22 LTS for the Angular frontend. The frontend folder includes `.nvmrc` and `.node-version` files so version managers can switch to the correct runtime.
If you use the provided `scripts\start-frontend-local.cmd` script, it will prefer the local portable Node.js 22 runtime and fall back to the system Node.js installation only when the portable runtime is not available.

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

## Run Backend Locally

Go to the Spring Boot project folder:

```powershell
cd backend/mjav-api
```

Set the required local environment variables before starting the backend:

```powershell
$env:MJAV_DB_PASSWORD="your-local-database-password"
$env:MJAV_JWT_SECRET="replace-with-a-long-random-secret-at-least-32-characters"
```

Start Spring Boot:

```powershell
mvn spring-boot:run
```

The backend runs on:

```text
http://localhost:8080
```

For the full list of backend environment variables, see:

```text
backend/mjav-api/.env.example
```

## Optional Docker MySQL

If you do not want to install MySQL manually, start the local Docker database:

```powershell
docker compose -f deployment/docker/docker-compose.mysql.yml up -d
```

Docker setup details are available in:

```text
deployment/docker/README.md
```

The backend also includes a Dockerfile for container-based deployment:

```text
backend/mjav-api/Dockerfile
```

The frontend includes a Dockerfile that builds Angular with Node.js 22 and serves the app with Nginx:

```text
frontend/mjav-website/Dockerfile
```

## Login

The Angular login page now calls the Spring Boot backend login API:

```text
POST /api/auth/login
```

User passwords are stored as BCrypt hashes in MySQL. Local login users should be created through the backend/database setup flow, not hardcoded in the frontend.

## Documentation

Project documentation is available in the `docs/` folder.

Project changes are summarized in:

```text
CHANGELOG.md
```

AWS deployment planning is available in:

```text
deployment/aws/README.md
```

Before creating AWS resources, use this readiness checklist:

```text
docs/architecture/pre-aws-readiness-checklist.md
```

## Local Project Checks

Run the main local checks before committing larger batches:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/check-project.ps1
```

This runs the Git whitespace check, Angular TypeScript check, Angular production build, and Spring Boot backend tests.

The script uses the portable Node.js 22 runtime when available. If no portable runtime is found, it stops early when the active Node.js version is not Node 22 LTS.

## AWS Deployment Next Steps

- Create AWS resources for S3, CloudFront, backend hosting, RDS MySQL, and CloudWatch.
- Configure production environment variables and secrets in AWS.
- Deploy the Angular production build and Spring Boot backend artifact/container.
- Run the post-deployment smoke test from `docs/architecture/pre-aws-readiness-checklist.md`.
