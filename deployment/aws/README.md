# AWS Deployment Runbook

This runbook describes the planned AWS deployment path for the MJAV full-stack application.

## Target Architecture

- Angular frontend: Amazon S3 + Amazon CloudFront
- Spring Boot backend: AWS Elastic Beanstalk or Amazon ECS
- MySQL database: Amazon RDS for MySQL
- Logs and metrics: Amazon CloudWatch
- Health checks: Spring Boot Actuator

## 1. Frontend Build

Use Node.js 22 LTS.

```powershell
cd frontend/mjav-website
npm ci
npm run build
```

Angular output:

```text
frontend/mjav-website/dist/mjav-website/browser
```

Upload the browser output to the S3 bucket that hosts the frontend.

You can also generate both frontend and backend deployable files together:

```powershell
powershell -ExecutionPolicy Bypass -File scripts/package-deployment-artifacts.ps1
```

This creates ignored local deployment files under:

```text
deployment/artifacts/
```

## 2. CloudFront Setup

Configure CloudFront with:

- S3 frontend bucket as the default origin
- Backend application URL as a second origin for API traffic
- HTTPS certificate through AWS Certificate Manager
- Default root object: `index.html`
- SPA fallback from `403` or `404` to `/index.html`

Add a CloudFront behavior for:

```text
/api/*
```

Route this behavior to the backend origin, allow the required HTTP methods, and disable caching for API responses. The Angular frontend uses relative `/api/...` URLs, so this CloudFront behavior is required when the frontend and backend share the same public domain.

## 3. Backend Build

```powershell
cd backend/mjav-api
mvn clean package
```

Backend artifact:

```text
backend/mjav-api/target/mjav-api-0.0.1-SNAPSHOT.jar
```

## 4. Backend Environment Variables

Set these in Elastic Beanstalk, ECS task definition, or the chosen backend hosting service:

```text
SPRING_PROFILES_ACTIVE=prod
MJAV_DB_URL=jdbc:mysql://<rds-endpoint>:3306/mjav_rubber_band_company?useSSL=true&serverTimezone=UTC
MJAV_DB_USERNAME=<rds-username>
MJAV_DB_PASSWORD=<rds-password>
MJAV_JWT_SECRET=<long-random-production-secret>
MJAV_CORS_ALLOWED_ORIGINS=https://www.mjavrubberbands.com,https://mjavrubberbands.com
```

Optional:

```text
MJAV_JWT_EXPIRATION_MS=86400000
PORT=8080
```

## 5. RDS MySQL

Create an RDS MySQL instance with:

- Private networking where possible
- Backups enabled
- Storage autoscaling enabled for production
- Security group allowing backend access only

Flyway will run schema migrations when the backend starts.

## 6. Backend Health Checks

Use:

```text
/actuator/health
```

Only `health` and `info` Actuator endpoints are exposed.

## 7. Post-Deployment Verification

- Open frontend through CloudFront URL.
- Confirm public product pages load.
- Submit a public enquiry.
- Log in as admin.
- Confirm admin can view the enquiry.
- Log in as customer.
- Confirm customer can see only their own records.
- Check backend logs in CloudWatch.

## Before Starting AWS

Complete the project readiness checklist first:

```text
docs/architecture/pre-aws-readiness-checklist.md
```

## Security Notes

- Do not store production secrets in Git.
- Use AWS-managed environment variables or Secrets Manager.
- Restrict RDS access to the backend security group.
- Keep production CORS origins limited to real frontend domains.
