# 16 - Security Review

## Summary

The project includes important security foundations: BCrypt password hashing, JWT authentication, route protection, backend role authorization, account approval statuses, password reset tokens, validation DTOs, and ignored generated/secrets files.

## Findings

| Finding | Severity | Location | Explanation | Recommended fix |
|---|---|---|---|---|
| JWT stored in localStorage | Medium | `frontend/.../auth.ts` | Easy to use, but XSS can steal token | Consider secure HTTP-only cookies later |
| No rate limiting | Medium | Backend security | Login/reset endpoints can be repeatedly called | Add rate limiting before production |
| No account lockout | Medium | `AuthService` | Many failed logins are not blocked | Add failed-attempt tracking |
| Production email not configured in repo | Medium | env config | Code exists, but SMTP/SES values must be set | Configure SES/SMTP in AWS |
| No CSRF strategy for cookie auth | Informational | Current JWT header flow | Less relevant while using Bearer token | Revisit if moving to cookies |
| Missing file upload security | Informational | Not implemented | No file upload feature found | If added, validate type/size/storage |
| Local example passwords in docs/scripts | Low | docs/scripts | Examples are not production secrets | Keep examples fake and never reuse |
| No dependency vulnerability report included | Low | package/pom | Dependencies exist but vulnerability scan not documented | Add npm audit/Maven OWASP check later |

## Positive Security Practices

- Passwords are hashed with BCrypt.
- Password reset stores token hash, not raw token.
- Reset tokens expire and can be marked used.
- Backend role checks protect APIs.
- Admin-only routes are restricted.
- Flyway manages schema changes.
- Production secrets are expected through environment variables.

## Urgent Before Production

1. Use strong production JWT secret.
2. Use HTTPS only.
3. Configure CORS to real domains only.
4. Restrict RDS access to backend only.
5. Configure real email safely.
6. Disable local seed users.
