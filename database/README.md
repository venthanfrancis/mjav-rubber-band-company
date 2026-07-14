# Database Notes

The application database is MySQL.

Schema changes are managed by Flyway migration files inside the Spring Boot backend:

```text
backend/mjav-api/src/main/resources/db/migration
```

Use that folder for table changes that must run with the application.

The `database/` folder can be used for supporting SQL notes, manual investigation scripts, or non-application database documentation. Do not place production passwords or connection strings here.
