# 21 - How to Explain the Project

## Honest 30-Second Explanation

This is an AI-assisted full-stack B2B web application for a rubber band manufacturing business. It has a public product website, customer portal, and admin panel. The frontend is Angular, the backend is Java Spring Boot, and the database is MySQL. It supports registration with admin approval, JWT login, product browsing, enquiries, quotations, orders, invoices, support messages, and deployment preparation for AWS.

## 1-Minute Explanation

The project models a wholesale business flow. Public visitors can browse products and send enquiries. Customers can create an account, but they must wait for admin approval before logging in. After approval, customers can see their own enquiries, quotations, orders, invoices, and support messages. Admin users can manage the full business workflow. The backend uses Spring Security, JWT, BCrypt password hashing, Flyway migrations, and JUnit/Mockito tests.

## 3-Minute Technical Explanation

The frontend is an Angular single-page app with separate public, customer, admin, and auth routes. It uses services to call REST APIs and guards to protect role-based routes. The backend is a Spring Boot REST API with controllers, services, repositories, entities, DTOs, and exception handling. MySQL stores business records, and Flyway manages schema migrations. Security uses JWT tokens, BCrypt password hashing, account statuses, and role-based endpoint rules. The project also includes password reset, account approval email logic, PDF generation, Docker files, GitHub Actions, and AWS deployment documentation.

## How to Explain AI Assistance

Say this honestly:

> I built this as an AI-assisted learning project. I used AI to help generate and refine code, but I am studying the final system carefully. I can explain the architecture, major files, business flow, security flow, database tables, and deployment plan.

Do not claim you wrote every line manually from memory. Instead, show that you understand how it works.

## Interview Questions and Good Answers

| Question | Good answer |
|---|---|
| Why Angular? | It provides components, routing, forms, services, and a strong enterprise frontend structure. |
| Why Spring Boot? | It is common for enterprise Java APIs and supports security, database access, validation, and testing. |
| How are passwords stored? | Passwords are hashed with BCrypt; the real password is not stored. |
| How are users protected? | JWT login plus backend role rules in Spring Security. |
| How is the database created? | Flyway migration SQL files create/update MySQL tables. |
| What would you improve? | Add OpenAPI docs, E2E tests, rate limiting, account lockout, real AWS deployment, and product categories. |
