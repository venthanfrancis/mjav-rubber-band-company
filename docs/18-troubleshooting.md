# 18 - Troubleshooting

## Frontend Does Not Start

Meaning: Angular dev server failed.

Check:

```powershell
cd frontend/mjav-website
npm install
npm start
```

Common fixes:

- Make sure you are in `frontend/mjav-website`.
- Use Node.js 22.
- Delete generated `.angular` only when servers are stopped.

## Backend Does Not Start

Check:

```powershell
cd backend/mjav-api
mvn spring-boot:run
```

Common causes:

- MySQL not running.
- Wrong `MJAV_DB_PASSWORD`.
- Port `8080` already in use.
- Missing `MJAV_JWT_SECRET`.

## API Returns 401

Meaning: not authenticated. Login again.

## API Returns 403

Meaning: logged in but wrong role. Example: customer trying admin route.

## API Returns 500

Meaning: backend error. Check backend terminal logs.

## CORS Error

Meaning: browser blocked frontend/backend communication. In local development use Angular proxy. In production set `MJAV_CORS_ALLOWED_ORIGINS`.

## Images Not Loading

Check:

- Image path in Angular template.
- File exists under `src/assets`.
- Browser network tab.

## Email Not Sent

Check:

- `MJAV_MAIL_ENABLED`
- SMTP host/port/user/password.
- SES verification if using AWS.
- Backend logs.

## Database Table Missing

Check Flyway migrations and backend startup logs. Flyway should apply migrations automatically.

## Build Fails

Run:

```powershell
cd D:\Portfolio\MJAV\rubber-band-company
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\check-project.ps1
```

Read the first failing section.
