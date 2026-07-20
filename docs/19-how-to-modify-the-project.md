# 19 - How to Modify the Project

## Change Company Name

Search for current names:

```powershell
rg "MJAV|Rubber Band"
```

Likely files:

- Public header/footer components.
- Login/register pages.
- `README.md`.
- Docs.

Test: run frontend and check pages.

## Change Logo

Files to inspect:

- `frontend/mjav-website/src/app/header`
- `frontend/mjav-website/src/app/footer`
- layout components
- auth pages

If using an image logo, place it in `src/assets`.

## Change Colors

Edit CSS files:

- `frontend/mjav-website/src/styles.css`
- component CSS files.

Run:

```powershell
npm run typecheck
npm run build
```

## Add a Menu Item

1. Add a route in `app.routes.ts`.
2. Add link in public layout/header.
3. Create component files.
4. Test desktop and mobile navigation.

## Add a Product Field

This touches frontend, backend, and database:

1. Add Flyway migration column.
2. Update `Product` entity.
3. Update `ProductRequestDto` and `ProductResponseDto`.
4. Update `ProductService`.
5. Update Angular product/admin pages.
6. Run backend tests and frontend build.

## Add a New API

1. Create or update controller method.
2. Add service method.
3. Add repository query if needed.
4. Add DTOs.
5. Add security rule in `SecurityConfig.java` if protected.
6. Add Angular service method.
7. Add tests.

## Add a New User Role

1. Update `UserRole.java`.
2. Update backend security rules.
3. Update frontend `UserRole` type.
4. Update route guards and UI logic.
5. Update tests.
6. Add migration only if database values need transformation.

## Change Email Template

Edit:

```text
backend/mjav-api/src/main/java/com/mjav/rubberband/service/PasswordResetService.java
backend/mjav-api/src/main/java/com/mjav/rubberband/service/AccountApprovalEmailService.java
```

Do not include passwords or tokens except secure reset links.

## Change Database Credentials

Never change credentials in source code for production. Use environment variables:

- `MJAV_DB_URL`
- `MJAV_DB_USERNAME`
- `MJAV_DB_PASSWORD`
