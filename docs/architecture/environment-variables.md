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
| `MJAV_MAIL_ENABLED` | Yes for password reset email | Enables real outgoing email | `false` |
| `MJAV_MAIL_HOST` | Yes when mail is enabled | SMTP host | `localhost` |
| `MJAV_MAIL_PORT` | Yes when mail is enabled | SMTP port | `1025` |
| `MJAV_MAIL_USERNAME` | Yes when SMTP requires login | SMTP username | `replace-with-smtp-username` |
| `MJAV_MAIL_PASSWORD` | Yes when SMTP requires login | SMTP password | `replace-with-smtp-password` |
| `MJAV_MAIL_SMTP_AUTH` | No | Enables SMTP auth | `false` |
| `MJAV_MAIL_STARTTLS_ENABLE` | No | Enables SMTP STARTTLS | `false` |
| `MJAV_MAIL_FROM` | No | Sender email address | `no-reply@mjav.ca` |
| `MJAV_PASSWORD_RESET_URL` | Yes in production | Frontend reset-password page URL | `http://localhost:4200/reset-password` |
| `MJAV_PASSWORD_RESET_EXPIRY_MINUTES` | No | Reset token lifetime | `30` |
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
MJAV_MAIL_ENABLED
MJAV_MAIL_HOST
MJAV_MAIL_PORT
MJAV_MAIL_USERNAME
MJAV_MAIL_PASSWORD
MJAV_PASSWORD_RESET_URL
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
