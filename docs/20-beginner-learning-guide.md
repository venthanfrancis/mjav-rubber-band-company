# 20 - Beginner Learning Guide

## Stage 1: Basic Web Concepts

Learn: browser, server, request, response, URL.

Project practice: Open `/products`, then watch the Network tab for `/api/products`.

## Stage 2: HTML and CSS

Learn: headings, buttons, forms, classes, responsive layout.

Project files:

- `frontend/mjav-website/src/app/home/home.html`
- `frontend/mjav-website/src/app/home/home.css`

Practice: change one heading and one spacing value.

## Stage 3: JavaScript and TypeScript

Learn: variables, functions, objects, arrays, types.

Project files:

- `frontend/mjav-website/src/app/core/services/product.ts`

Practice: read the `ProductResponse` interface.

## Stage 4: Angular

Learn: component, route, service, form, guard.

Project files:

- `app.routes.ts`
- `core/services/auth.ts`
- `features/auth/pages/login/login.ts`

Practice: trace login from page to service.

## Stage 5: Java and Spring Boot

Learn: class, method, annotation, controller, service.

Project files:

- `MjavApiApplication.java`
- `AuthController.java`
- `AuthService.java`

Practice: explain what `POST /api/auth/login` does.

## Stage 6: SQL and Database

Learn: table, row, primary key, foreign key.

Project files:

- `db/migration/V1__initial_schema.sql`
- `entity/User.java`
- `repository/UserRepository.java`

Practice: identify which table stores products.

## Stage 7: Authentication

Learn: password hash, JWT, role, authorization.

Project files:

- `SecurityConfig.java`
- `JwtService.java`
- `auth-interceptor.ts`

Practice: explain why customers cannot access admin pages.

## Stage 8: Testing

Learn: unit test, mock, assertion.

Project files:

- `AuthServiceTest.java`
- `SecurityConfigTest.java`

Practice: run `mvn test`.

## Stage 9: Deployment

Learn: build, artifact, environment variable, cloud hosting.

Project files:

- `scripts/package-deployment-artifacts.ps1`
- `deployment/aws/README.md`

Practice: generate deployment ZIPs.
