# Changelog

## Unreleased

### Added

- GitHub Actions CI for backend tests, frontend typecheck, and frontend production build.
- Spring Boot Actuator health and info endpoints.
- Centralized backend CORS configuration.
- Production Spring Boot profile.
- Flyway database migration setup with initial schema.
- Backend and frontend Dockerfiles.
- Optional Docker Compose MySQL setup for local development.
- Safe backend environment example file.
- Local project check script.
- API smoke-test documentation.
- Manual QA checklist.
- AWS deployment runbook.
- Security notes covering authentication, authorization, password hashing, CORS, and data isolation.
- Repository formatting files: `.editorconfig` and `.gitattributes`.
- Node.js 22 project version files for frontend consistency.

### Changed

- Frontend API error handling now uses a shared helper.
- Public, customer, and admin layouts are refined for mobile and desktop readiness.
- Local project check script now includes the Angular production build and enforces Node.js 22 LTS.
- Admin UI hides admin-only links from non-admin staff users.
- Backend API errors avoid exposing unexpected internal exception details.
- Hibernate schema mode now validates database structure instead of updating tables automatically.
- Project documentation now reflects the implemented full-stack system and AWS deployment readiness.
