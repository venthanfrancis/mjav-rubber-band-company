# 13 - Configuration

## Configuration Meaning

Configuration means settings that control how the application runs without changing the code.

## Important Files

| File | Purpose |
|---|---|
| `backend/mjav-api/src/main/resources/application.properties` | Local/default backend settings |
| `backend/mjav-api/src/main/resources/application-prod.properties` | Production backend settings |
| `backend/mjav-api/.env.example` | Safe example backend environment variables |
| `frontend/mjav-website/proxy.conf.json` | Local Angular proxy to backend |
| `frontend/mjav-website/angular.json` | Angular build settings |
| `frontend/mjav-website/package.json` | Frontend dependencies/scripts |
| `backend/mjav-api/pom.xml` | Backend dependencies/build |

## Important Environment Variables

| Variable | Purpose | Required in production | Safe example |
|---|---|---:|---|
| `SPRING_PROFILES_ACTIVE` | Selects Spring profile | Yes | `prod` |
| `MJAV_DB_URL` | MySQL JDBC URL | Yes | `jdbc:mysql://host:3306/db` |
| `MJAV_DB_USERNAME` | DB username | Yes | `mjav_app` |
| `MJAV_DB_PASSWORD` | DB password | Yes | `replace-with-secret` |
| `MJAV_JWT_SECRET` | JWT signing secret | Yes | `replace-with-long-random-secret` |
| `MJAV_JWT_EXPIRATION_MS` | Token lifetime | No | `86400000` |
| `MJAV_CORS_ALLOWED_ORIGINS` | Allowed frontend domains | Yes | `https://www.example.com` |
| `MJAV_MAIL_ENABLED` | Enables real email | Yes for email | `true` |
| `MJAV_MAIL_HOST` | SMTP host | Yes for email | `email-smtp.region.amazonaws.com` |
| `MJAV_MAIL_PORT` | SMTP port | Yes for email | `587` |
| `MJAV_MAIL_USERNAME` | SMTP username | Yes for email | `smtp-user` |
| `MJAV_MAIL_PASSWORD` | SMTP password | Yes for email | `replace-with-secret` |
| `MJAV_MAIL_FROM` | Sender email | Yes for email | `no-reply@example.com` |
| `MJAV_PASSWORD_RESET_URL` | Frontend reset page | Yes | `https://www.example.com/reset-password` |

## Development vs Production

Development can use local MySQL, local seed users, and disabled email. Production should use AWS/RDS, strong secrets, real SMTP/SES, HTTPS, and no local seed users.

## Missing Variable Problems

- Missing DB variables: backend cannot connect to MySQL.
- Missing JWT secret: login token generation is unsafe or fails.
- Missing mail variables: password reset/approval email cannot be sent in production.
- Wrong CORS origins: frontend may fail to call backend after deployment.
