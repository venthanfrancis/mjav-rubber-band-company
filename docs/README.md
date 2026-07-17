# MJAV Project Documentation

This folder contains planning and technical documentation for the MJAV rubber band wholesale management project.

## Documentation Structure

- `requirements/project-overview.md` - project purpose, scope, and current status
- `requirements/user-roles.md` - public, customer, admin, and staff responsibilities
- `requirements/business-flow.md` - enquiry, quotation, order, and invoice workflow
- `architecture/frontend-architecture.md` - Angular frontend structure and routing approach
- `architecture/backend-architecture.md` - Spring Boot backend structure
- `architecture/system-diagram.md` - high-level system and business-flow diagrams
- `architecture/security-notes.md` - authentication, authorization, secrets, and data isolation
- `architecture/deployment-plan.md` - planned AWS deployment approach
- `architecture/environment-variables.md` - local and production environment configuration
- `../deployment/docker/README.md` - optional local MySQL setup with Docker
- `../deployment/aws/README.md` - AWS deployment runbook
- `../database/README.md` - database notes and Flyway migration location
- `testing/manual-test-plan.md` - manual QA checklist for roles and workflows
- `testing/full-flow-test-checklist.md` - step-by-step local full-flow test with demo credentials
- `testing/api-smoke-tests.md` - local curl checks for important backend APIs

## Project Goal

MJAV is designed as a full-stack B2B wholesale rubber band company application. The public website supports company information and product enquiries. The customer portal allows buyers to view their own business records. The admin panel supports internal management of enquiries, quotations, orders, invoices, products, users, and reports.

The current implementation includes the Angular frontend, Spring Boot backend, MySQL database connection, JWT authentication, role-based portals, admin workflows, backend tests, Docker build files, CI checks, and AWS deployment documentation. The project is locally prepared for AWS deployment; the actual AWS resources still need to be created and configured.
