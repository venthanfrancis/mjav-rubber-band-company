# MJAV Rubber Band Manufacture Documentation

This folder explains the MJAV B2B wholesale rubber-band website in beginner-friendly language.

The project has three main parts:

1. Angular frontend: the website and portal screens users see in the browser.
2. Spring Boot backend: the Java API that handles business logic, security, and database access.
3. MySQL database: the place where users, customers, products, enquiries, quotations, orders, invoices, and messages are stored.

Use this documentation as your personal learning manual. Start with the overview, then read the frontend/backend/database sections, then use the testing and troubleshooting guides while running the project.

## Recommended Reading Order

1. [01 - Project Overview](01-project-overview.md)
2. [02 - Technologies Used](02-technologies-used.md)
3. [03 - Project Folder Structure](03-project-folder-structure.md)
4. [04 - Local Setup and Running](04-local-setup-and-running.md)
5. [05 - Frontend Explanation](05-frontend-explanation.md)
6. [06 - Backend Explanation](06-backend-explanation.md)
7. [07 - Database Documentation](07-database-documentation.md)
8. [08 - API Documentation](08-api-documentation.md)
9. [09 - Authentication and Authorization](09-authentication-and-authorization.md)
10. [10 - Business Workflows](10-business-workflows.md)
11. [23 - Feature Audit](23-feature-audit.md)
12. [25 - Current Status and Next Steps](25-current-status-and-next-steps.md)

## Main Documentation

| File | What it teaches |
|---|---|
| [01 - Project Overview](01-project-overview.md) | What the website is, who uses it, and what has been built |
| [02 - Technologies Used](02-technologies-used.md) | Angular, Spring Boot, MySQL, Maven, npm, Docker, AWS notes, and why they are used |
| [03 - Project Folder Structure](03-project-folder-structure.md) | Where files live and what each folder does |
| [04 - Local Setup and Running](04-local-setup-and-running.md) | How to run frontend, backend, and MySQL locally |
| [05 - Frontend Explanation](05-frontend-explanation.md) | Angular pages, routes, services, guards, forms, layouts, and styling |
| [06 - Backend Explanation](06-backend-explanation.md) | Controllers, services, repositories, entities, DTOs, security, email, PDFs |
| [07 - Database Documentation](07-database-documentation.md) | MySQL tables, Flyway migrations, and relationships |
| [08 - API Documentation](08-api-documentation.md) | REST endpoints and how frontend/backend communicate |
| [09 - Authentication and Authorization](09-authentication-and-authorization.md) | Login, JWT, roles, password reset, account approval |
| [10 - Business Workflows](10-business-workflows.md) | End-to-end business flows |
| [11 - Admin Panel](11-admin-panel.md) | Admin pages and admin-only features |
| [12 - Customer Features](12-customer-features.md) | Customer portal features |
| [13 - Configuration](13-configuration.md) | Environment variables and configuration files |
| [14 - Deployment and Hosting](14-deployment-and-hosting.md) | AWS-ready deployment explanation |
| [15 - Testing Guide](15-testing-guide.md) | How to test the project |
| [16 - Security Review](16-security-review.md) | Security strengths, risks, and recommended fixes |
| [17 - Code Quality Review](17-code-quality-review.md) | Maintainability and improvement notes |
| [18 - Troubleshooting](18-troubleshooting.md) | Common errors and fixes |
| [19 - How to Modify the Project](19-how-to-modify-the-project.md) | How to safely change content, design, APIs, database, and config |
| [20 - Beginner Learning Guide](20-beginner-learning-guide.md) | Learning roadmap from zero knowledge |
| [21 - How to Explain the Project](21-how-to-explain-the-project.md) | Client and interview explanations |
| [22 - Glossary](22-glossary.md) | Simple meanings of technical words |
| [23 - Feature Audit](23-feature-audit.md) | What is complete, partial, missing, or unconfirmed |
| [24 - File-by-File Code Guide](24-file-by-file-code-guide.md) | Important source files and what they do |
| [25 - Current Status and Next Steps](25-current-status-and-next-steps.md) | What remains before production/AWS |
| [Documentation Report](DOCUMENTATION-REPORT.md) | What was inspected and created |
| [.env Example](.env.example) | Safe placeholder environment variables |

## Supporting Existing Documentation

| Folder/File | Purpose |
|---|---|
| [requirements/project-overview.md](requirements/project-overview.md) | Original project requirement notes |
| [requirements/user-roles.md](requirements/user-roles.md) | User role responsibilities |
| [requirements/business-flow.md](requirements/business-flow.md) | Business workflow notes |
| [architecture/frontend-architecture.md](architecture/frontend-architecture.md) | Frontend architecture notes |
| [architecture/backend-architecture.md](architecture/backend-architecture.md) | Backend architecture notes |
| [architecture/system-diagram.md](architecture/system-diagram.md) | System diagrams |
| [architecture/security-notes.md](architecture/security-notes.md) | Security notes |
| [architecture/deployment-plan.md](architecture/deployment-plan.md) | Deployment planning |
| [architecture/environment-variables.md](architecture/environment-variables.md) | Environment variable notes |
| [architecture/pre-aws-readiness-checklist.md](architecture/pre-aws-readiness-checklist.md) | Before-AWS checklist |
| [architecture/aws-deployment-checklist.md](architecture/aws-deployment-checklist.md) | AWS setup checklist |
| [testing/manual-test-plan.md](testing/manual-test-plan.md) | Manual test checklist |
| [testing/full-flow-test-checklist.md](testing/full-flow-test-checklist.md) | Full local workflow testing |
| [testing/api-smoke-tests.md](testing/api-smoke-tests.md) | API smoke test examples |

## External Project Documentation

| File | Purpose |
|---|---|
| [../deployment/docker/README.md](../deployment/docker/README.md) | Optional local MySQL Docker setup |
| [../deployment/aws/README.md](../deployment/aws/README.md) | AWS deployment runbook |
| [../database/README.md](../database/README.md) | Database notes |

## How to Use This Documentation

1. Read the beginner explanations first.
2. Open the file paths mentioned in the docs while reading.
3. Run the project locally using [04 - Local Setup and Running](04-local-setup-and-running.md).
4. Test the project using [15 - Testing Guide](15-testing-guide.md).
5. Use [18 - Troubleshooting](18-troubleshooting.md) when something fails.
6. Before changing code, read [19 - How to Modify the Project](19-how-to-modify-the-project.md) and [24 - File-by-File Code Guide](24-file-by-file-code-guide.md).
7. Before showing the project to a client or deploying to AWS, read [25 - Current Status and Next Steps](25-current-status-and-next-steps.md).

## Important Reminder

Do not put real passwords, JWT secrets, database passwords, AWS keys, or customer private information into documentation or Git.
