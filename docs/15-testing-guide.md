# 15 - Testing Guide

## What Testing Means

Testing means checking that the software behaves correctly before you show it to users.

## Tests Found

Backend tests exist in:

```text
backend/mjav-api/src/test/java/com/mjav/rubberband
```

They use JUnit and Mockito.

## Run All Checks

```powershell
cd D:\Portfolio\MJAV\rubber-band-company
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\check-project.ps1
```

This checks:

- Git whitespace.
- Angular TypeScript.
- Angular production build.
- Backend Maven tests.

## Run Backend Tests Only

```powershell
cd backend/mjav-api
mvn test
```

Recent packaging check passed with `120 tests, 0 failures`.

## Run Frontend Type Check

```powershell
cd frontend/mjav-website
npm run typecheck
```

## Manual Test Checklist

- Public pages load.
- Product list and product details load.
- Catalogue download works.
- Public enquiry submits.
- Customer registration creates pending user.
- Pending user cannot login.
- Admin approves user.
- Approved customer can login.
- Customer sees only own data.
- Admin can manage enquiries, quotations, orders, invoices.
- Password reset creates token and changes password.
- Unauthorized pages are blocked.

## Missing Testing Areas

- Full frontend unit test coverage.
- Playwright/Cypress E2E tests.
- Testcontainers database integration tests.
- Rate-limit/security tests.
