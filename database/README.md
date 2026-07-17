# Database Notes

The application database is MySQL.

## Local Database Setup

For local development, the backend expects this default database connection:

```text
Database: mjav_rubber_band_company
Username: mjav_app
Password: Mjav@12345
Port: 3306
```

Run this SQL script in MySQL Workbench or the MySQL command line:

```text
database/mysql/setup-local-database.sql
```

The script creates the local database, creates the `mjav_app` user, grants access to the MJAV database, and refreshes privileges.

MySQL command line example:

```powershell
mysql -u root -p < database/mysql/setup-local-database.sql
```

After the database exists, start the backend. Flyway will create and update the application tables automatically from the backend migration files.

Schema changes are managed by Flyway migration files inside the Spring Boot backend:

```text
backend/mjav-api/src/main/resources/db/migration
```

Use that folder for table changes that must run with the application.

The `database/` folder can be used for supporting SQL notes, manual investigation scripts, or non-application database documentation. Do not place production passwords or connection strings here.

The local password in `setup-local-database.sql` is only for development. Use AWS Secrets Manager or environment variables for production credentials.
