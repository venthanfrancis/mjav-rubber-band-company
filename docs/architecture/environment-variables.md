# Environment Variables

This project uses environment variables for values that change between local development and production deployment.

Do not commit real passwords, JWT secrets, database URLs, or AWS credentials.

## Backend Variables

| Variable | Required | Used For | Local Example |
| --- | --- | --- | --- |
| `MJAV_DB_URL` | Yes in production | MySQL JDBC connection URL | `jdbc:mysql://localhost:3306/mjav_rubber_band_company?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC` |
| `MJAV_DB_USERNAME` | Yes in production | MySQL username | `mjav_app` |
| `MJAV_DB_PASSWORD` | Yes | MySQL password | `replace-with-local-database-password` |
| `MJAV_JWT_SECRET` | Yes | Signing login tokens | `replace-with-a-long-random-secret-at-least-32-characters` |
| `MJAV_JWT_EXPIRATION_MS` | No | Token lifetime in milliseconds | `86400000` |
| `MJAV_CORS_ALLOWED_ORIGINS` | Yes in production | Allowed frontend domains | `http://localhost:4200` |
| `MJAV_SEED_LOCAL_USERS` | No | Enables local seed users | `false` |
| `MJAV_ADMIN_PASSWORD` | Only when seeding | Local admin seed password | `replace-only-when-seeding-local-admin` |
| `PORT` | No | Backend HTTP port in deployment | `8080` |

## Local Setup Reference

The backend includes a safe example file:

```text
backend/mjav-api/.env.example
```

This file contains placeholder values only. It is safe to commit.

## Local Development

For local PowerShell usage, set the required variables before starting Spring Boot:

```powershell
$env:MJAV_DB_PASSWORD="your-local-database-password"
$env:MJAV_JWT_SECRET="replace-with-a-long-random-secret-at-least-32-characters"
```

Then run:

```powershell
cd backend/mjav-api
mvn spring-boot:run
```

## Production Deployment

For production, use the `prod` Spring profile:

```text
SPRING_PROFILES_ACTIVE=prod
```

Production should provide these values through AWS environment configuration, not local files:

```text
MJAV_DB_URL
MJAV_DB_USERNAME
MJAV_DB_PASSWORD
MJAV_JWT_SECRET
MJAV_CORS_ALLOWED_ORIGINS
```

## Database Migration Behavior

Flyway runs database migrations during backend startup.

Hibernate uses schema validation:

```text
spring.jpa.hibernate.ddl-auto=validate
```

This means table changes should be made through Flyway migration files, not by relying on Hibernate to update the database automatically.

## CORS

Local development allows:

```text
http://localhost:4200
```

Production should use real frontend domains:

```text
https://www.mjavrubberbands.com,https://mjavrubberbands.com
```
