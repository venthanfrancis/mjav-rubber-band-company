# 14 - Deployment and Hosting

## Current Deployment Status

The project is not deployed by these files alone. The repository contains deployment preparation:

- AWS runbook: `deployment/aws/README.md`
- AWS checklist: `docs/architecture/aws-deployment-checklist.md`
- Packaging script: `scripts/package-deployment-artifacts.ps1`
- Dockerfiles for frontend and backend.
- Docker Compose file for local MySQL.

## Recommended AWS Architecture

```mermaid
flowchart LR
    User["User Browser"] --> CF["CloudFront"]
    CF --> S3["S3 Angular Static Files"]
    CF --> Backend["Elastic Beanstalk Spring Boot"]
    Backend --> RDS["RDS MySQL"]
    Backend --> SES["Amazon SES SMTP"]
    Backend --> Logs["CloudWatch Logs"]
```

## Frontend Hosting

Recommended:

- Build Angular.
- Upload `frontend-browser.zip` content to S3.
- Serve through CloudFront.
- Configure SPA fallback to `index.html`.

## Backend Hosting

Recommended first step:

- Elastic Beanstalk with Java 21.
- Upload Spring Boot JAR from `backend-jar.zip`.
- Set environment variables in AWS.

## Database Hosting

Recommended:

- Amazon RDS for MySQL.
- Private access from backend security group.
- Backups enabled.

## Email Hosting

Recommended:

- Amazon SES SMTP.
- Verify sender/domain.
- Move out of SES sandbox before sending to real customers.

## Generate Deployment Artifacts

```powershell
cd D:\Portfolio\MJAV\rubber-band-company
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\package-deployment-artifacts.ps1
```

Expected output:

```text
deployment/packages/package-YYYYMMDDHHMMSS/frontend-browser.zip
deployment/packages/package-YYYYMMDDHHMMSS/backend-jar.zip
```

## Cost Areas

- Domain registration.
- S3 storage.
- CloudFront traffic.
- Elastic Beanstalk compute.
- RDS MySQL instance/storage/backups.
- CloudWatch logs.
- SES email.

## Rollback

Keep the previous frontend ZIP and backend JAR. If a deployment fails, redeploy the previous known-good package and check CloudWatch logs.
