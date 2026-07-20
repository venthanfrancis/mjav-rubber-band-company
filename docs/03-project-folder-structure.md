# 03 - Project Folder Structure

## Important Folder Tree

```text
rubber-band-company/
  backend/mjav-api/
    src/main/java/com/mjav/rubberband/
      controller/
      service/
      repository/
      entity/
      dto/
      security/
      config/
      exception/
    src/main/resources/
      application.properties
      application-prod.properties
      db/migration/
    src/test/java/
    pom.xml
    Dockerfile
  frontend/mjav-website/
    src/app/
      core/
      layouts/
      features/
      home/
      about/
      products/
      product-detail/
      industries/
      contact/
    src/assets/
    package.json
    angular.json
    proxy.conf.json
    Dockerfile
    nginx.conf
  database/
  deployment/
  docs/
  scripts/
  README.md
```

## Frontend Files

| Path | Purpose | Edit normally? |
|---|---|---|
| `frontend/mjav-website/src/app/app.routes.ts` | Main Angular routes | Yes, when adding pages |
| `frontend/mjav-website/src/app/core/services` | API calling services | Yes, when APIs change |
| `frontend/mjav-website/src/app/core/guards` | Route protection | Rarely |
| `frontend/mjav-website/src/app/core/interceptors` | Adds JWT token to API calls | Rarely |
| `frontend/mjav-website/src/app/layouts` | Public/admin/customer page shells | Sometimes |
| `frontend/mjav-website/src/app/features` | Auth, admin, customer pages | Yes |
| `frontend/mjav-website/src/assets` | Images/static files | Yes |
| `frontend/mjav-website/package-lock.json` | Locked dependency versions | Do not edit manually |

## Backend Files

| Path | Purpose | Edit normally? |
|---|---|---|
| `controller/` | API endpoints | Yes, when adding APIs |
| `service/` | Business logic | Yes |
| `repository/` | Database access | Sometimes |
| `entity/` | Database table mappings | Yes, with migrations |
| `dto/` | Request/response shapes | Yes |
| `security/` | JWT and role security | Carefully |
| `exception/` | Error handling | Sometimes |
| `db/migration/` | Database schema changes | Yes, with care |
| `pom.xml` | Java dependencies/build | Sometimes |

## Generated or Ignored Files

Do not commit generated output:

- `frontend/mjav-website/dist/`
- `frontend/mjav-website/.angular/`
- `backend/mjav-api/target/`
- `deployment/packages/`
- `backend/mjav-api/logs/`

## What Could Break If Deleted

- Delete `app.routes.ts`: frontend navigation breaks.
- Delete `SecurityConfig.java`: backend authorization breaks.
- Delete migrations: new databases cannot be built correctly.
- Delete `pom.xml`: backend cannot build.
- Delete `package.json`: frontend cannot install or run.
