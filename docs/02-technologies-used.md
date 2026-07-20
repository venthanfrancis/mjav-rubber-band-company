# 02 - Technologies Used

This document explains only technologies confirmed in the project files.

| Technology | Category | Where found | Beginner meaning | Why it is used |
|---|---|---|---|---|
| HTML | Frontend | Angular `.html` files | Page structure | Builds forms, headings, links, cards, buttons |
| CSS | Frontend | Angular `.css`, `src/styles.css` | Page styling | Controls colors, spacing, layout, mobile design |
| Bootstrap 5.3.3 | Frontend | `frontend/mjav-website/package.json` | Ready-made CSS library | Helps with responsive layout and UI structure |
| TypeScript | Frontend | Angular `.ts` files | JavaScript with types | Helps catch mistakes before running |
| Angular 22 | Frontend framework | `frontend/mjav-website/package.json` | Framework for browser apps | Components, routing, forms, services |
| RxJS | Frontend | Angular HTTP services | Async data library | Handles API call results through Observables |
| Node.js 22 | Frontend tooling | `package.json` engines | Runtime for frontend tools | Required by Angular CLI |
| npm | Frontend tooling | `package.json`, `package-lock.json` | Package installer | Installs Angular dependencies |
| Java 21 | Backend language | `pom.xml` | Backend programming language | Enterprise-style backend development |
| Spring Boot 3.5.3 | Backend framework | `pom.xml` | Java server framework | Runs REST API server |
| Spring Web | Backend API | `pom.xml`, controllers | HTTP API support | Handles GET/POST/PUT/PATCH requests |
| Spring Security | Backend security | `SecurityConfig.java` | API protection | Login, roles, JWT filter |
| Spring Data JPA | Backend database | repositories/entities | Java database mapping | Reads/writes MySQL through repositories |
| MySQL | Database | config and migrations | Relational database | Stores users, products, orders, etc. |
| Flyway | Database migrations | `db/migration/*.sql` | Database version tool | Creates/updates tables safely |
| Maven | Backend build | `pom.xml` | Java build tool | Runs tests and builds JAR |
| JUnit | Testing | `src/test/java` | Java testing framework | Verifies backend behavior |
| Mockito | Testing | `pom.xml`, tests | Fake dependency tool | Tests services without real dependencies |
| OpenPDF | Backend PDF | `pom.xml`, PDF services | PDF generation library | Creates invoice/catalogue PDFs |
| Spring Mail | Backend email | `pom.xml`, mail services | Email sender support | Password reset and approval emails |
| JWT | Security | `JwtService.java` | Signed login token | Lets backend identify logged-in users |
| Docker | DevOps | Dockerfiles, docker compose | Container tooling | Optional MySQL/app packaging |
| GitHub Actions | CI | `.github/workflows/ci.yml` | Automated checks | Runs build/test checks in GitHub |
| AWS documentation | Deployment plan | `deployment/aws/README.md` | Cloud hosting plan | S3, CloudFront, backend hosting, RDS |

## Important Notes

- Angular, Node, npm are mostly frontend concerns.
- Java, Spring Boot, Maven are backend concerns.
- MySQL and Flyway are database concerns.
- JUnit and Mockito are testing concerns.
- Docker, GitHub Actions, and AWS documentation are deployment/DevOps concerns.

## Common Alternatives

| Current choice | Common alternatives |
|---|---|
| Angular | React, Vue |
| Spring Boot | Node.js/Express, .NET, Django |
| MySQL | PostgreSQL, MariaDB |
| Maven | Gradle |
| JUnit/Mockito | TestNG, Spock |
| AWS | Azure, Google Cloud, Render, Railway |

## Why These Choices Are Good for a Canadian Bank Full-Stack Portfolio

Angular, Java, Spring Boot, SQL, role-based access, REST APIs, and testing are common enterprise skills. Banks often value structured backend design, authentication, authorization, data integrity, environment configuration, and deployment readiness. This project gives you examples of those topics, but you must be able to explain the code honestly and clearly.
