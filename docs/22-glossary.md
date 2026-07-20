# 22 - Glossary

| Word | Beginner meaning | Technical meaning | Project example |
|---|---|---|---|
| API | A way frontend talks to backend | HTTP endpoint contract | `/api/products` |
| Endpoint | A backend URL | Controller method mapped to URL | `POST /api/auth/login` |
| Frontend | Browser part | Angular SPA | `frontend/mjav-website` |
| Backend | Server part | Spring Boot REST API | `backend/mjav-api` |
| Database | Data storage | MySQL relational DB | `users`, `products` |
| Table | Data sheet | Relational database table | `customers` |
| Entity | Java table model | JPA class mapped to DB | `User.java` |
| DTO | Data transfer object | API request/response shape | `LoginRequestDto` |
| Controller | API receiver | Spring REST class | `ProductController` |
| Service | Business logic | Spring service class | `AuthService` |
| Repository | Database helper | Spring Data JPA interface | `UserRepository` |
| Route | Frontend URL mapping | Angular route config | `/admin/users` |
| Component | UI building block | Angular class/template/style | `Login` component |
| JWT | Login token | Signed bearer token | returned by login |
| Hashing | One-way protection | BCrypt password hash | `User.password` |
| CORS | Browser permission rule | Cross-origin resource sharing | frontend/backend domains |
| Migration | DB version change | Flyway SQL file | `V5__...sql` |
| Build | Compile/package app | Production output process | `npm run build`, `mvn package` |
| Deployment | Put app online | Hosting release | AWS S3/Beanstalk/RDS |
| Role | Permission group | `CUSTOMER`, `ADMIN`, `STAFF` | route/API protection |
| Guard | Frontend route check | Angular CanActivate | `role-guard.ts` |
| Interceptor | Request modifier | Adds JWT header | `auth-interceptor.ts` |
| Environment variable | Outside-code setting | OS/cloud config value | `MJAV_DB_PASSWORD` |
