# Deployment Plan

## Deployment Goal

The project is planned to be hosted on AWS after final local testing, production build verification, and deployment configuration are completed.

## Planned AWS Services

## Frontend

The Angular frontend can be hosted with:

- Amazon S3
- Amazon CloudFront

S3 stores the static frontend files. CloudFront provides faster global delivery and HTTPS support.

The frontend also includes a Dockerfile for local container verification or container-based hosting experiments:

```text
frontend/mjav-website/Dockerfile
```

## Backend

The Spring Boot backend can be hosted with one of these options:

- AWS Elastic Beanstalk
- Amazon ECS
- Amazon EC2

For this project, Elastic Beanstalk is a practical first option because it is simpler for deploying a Spring Boot application.

The backend also includes a Dockerfile, so ECS or container-based Elastic Beanstalk deployment can be used later:

```text
backend/mjav-api/Dockerfile
```

## Database

The MySQL database can be hosted with:

- Amazon RDS for MySQL

RDS is preferred over installing MySQL manually on a server because it supports managed backups, monitoring, and easier maintenance.

Database schema changes are managed with Flyway migrations. Hibernate validates the schema at startup instead of automatically updating tables.

For local development, an optional Docker Compose MySQL setup is available:

```text
deployment/docker/docker-compose.mysql.yml
```

## Logs And Monitoring

Monitoring can use:

- Amazon CloudWatch
- Spring Boot Actuator
- Structured application logs

The backend exposes these Actuator endpoints:

```text
/actuator/health
/actuator/info
```

Only health and info are exposed. Detailed health output is disabled.

## Deployment Phases

1. Complete Angular frontend.
2. Build Spring Boot backend.
3. Connect backend to MySQL.
4. Add authentication and role-based authorization.
5. Test the full business flow locally.
6. Build Angular production files.
7. Deploy frontend to S3 and CloudFront.
8. Deploy backend to AWS.
9. Deploy MySQL database using RDS.
10. Configure environment variables and monitoring.

## Backend Production Profile

The Spring Boot backend includes a production profile:

```text
application-prod.properties
```

Use this profile when deploying to AWS:

```text
SPRING_PROFILES_ACTIVE=prod
```

## Required Backend Environment Variables

Set these values in the AWS backend environment:

```text
MJAV_DB_URL
MJAV_DB_USERNAME
MJAV_DB_PASSWORD
MJAV_JWT_SECRET
MJAV_CORS_ALLOWED_ORIGINS
```

Optional:

```text
MJAV_JWT_EXPIRATION_MS
PORT
```

Example CORS value:

```text
https://www.mjavrubberbands.com,https://mjavrubberbands.com
```

## Local Environment Example

Use this file as a safe reference for required backend variables:

```text
backend/mjav-api/.env.example
```

It contains placeholder values only. Do not commit real database passwords, JWT secrets, or AWS credentials.

## Important Deployment Notes

- Do not commit real passwords, database URLs, or AWS keys.
- Use environment variables for secrets.
- Let Flyway manage database schema changes.
- Keep frontend and backend deployment steps documented.
- Test role-based access before making the project public.
