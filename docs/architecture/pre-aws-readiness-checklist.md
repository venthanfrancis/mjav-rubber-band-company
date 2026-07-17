# Pre-AWS Readiness Checklist

Use this checklist before creating or updating AWS infrastructure for the MJAV project.

## 1. Source Control

- Git working tree is clean.
- Latest changes are pushed to GitHub.
- GitHub Actions CI passes on the latest commit.
- No generated folders are committed:
  - `node_modules/`
  - `.angular/`
  - `dist/`
  - `target/`

## 2. Frontend

- Node.js 22 LTS is used for Angular builds.
- Dependencies install with `npm ci`.
- TypeScript passes:

```powershell
cd frontend/mjav-website
npm run typecheck
```

- Production build passes:

```powershell
cd frontend/mjav-website
npm run build
```

- Manual responsive checks are complete for:
  - Home
  - About Us
  - Products
  - Product Details
  - Industries
  - Quality
  - Enquiry
  - Contact Us
  - Login
  - Customer portal pages
  - Admin pages

## 3. Backend

- Java 21 is installed.
- Maven tests pass:

```powershell
cd backend/mjav-api
mvn test
```

- Production profile exists:

```text
backend/mjav-api/src/main/resources/application-prod.properties
```

- Database schema changes are handled by Flyway migrations only.
- Spring Boot Actuator health endpoint is available:

```text
/actuator/health
```

## 4. Database

- Local MySQL schema has been tested with Flyway.
- Production database will be Amazon RDS for MySQL.
- RDS access will be limited to the backend security group.
- Backups and storage autoscaling are planned before production use.

## 5. Security

- No real secrets are committed to Git.
- Passwords are stored as BCrypt hashes.
- JWT secret is at least 32 characters and stored in AWS environment configuration or Secrets Manager.
- Production CORS origins are limited to the real frontend domains.
- Customers can access only their own records.
- Admin-only APIs return `403` for customer users.

## 6. AWS Configuration

- Frontend target: S3 + CloudFront.
- CloudFront has a default S3 origin for Angular static files.
- CloudFront has a `/api/*` behavior that forwards requests to the backend origin with API caching disabled.
- Backend target: Elastic Beanstalk or ECS.
- Database target: RDS MySQL.
- Monitoring target: CloudWatch.
- Required backend environment variables are prepared:

```text
SPRING_PROFILES_ACTIVE=prod
MJAV_DB_URL
MJAV_DB_USERNAME
MJAV_DB_PASSWORD
MJAV_JWT_SECRET
MJAV_CORS_ALLOWED_ORIGINS
```

## 7. Post-Deployment Smoke Test

After AWS deployment:

- Open frontend through CloudFront.
- Confirm public pages load.
- Submit an enquiry.
- Log in as admin.
- Confirm admin can view the enquiry.
- Create or link a customer.
- Send a quotation.
- Log in as customer.
- Confirm customer can view only their own quotations, orders, invoices, and support messages.
- Check CloudWatch logs for startup or API errors.
