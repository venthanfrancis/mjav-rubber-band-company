# 09 - Authentication and Authorization

## Simple Meaning

Authentication means proving who you are. Authorization means checking what you are allowed to do.

## Login Method

The project uses JWT tokens. After successful login, the backend returns a token. Angular stores it in `localStorage` under:

```text
mjav_logged_in_user
```

## Roles

- `CUSTOMER`
- `ADMIN`
- `STAFF`

## Account Statuses

- `PENDING`
- `APPROVED`
- `REJECTED`

Only approved active users can login successfully.

## Registration Flow

```mermaid
sequenceDiagram
    participant User
    participant Angular
    participant RegistrationController
    participant AuthService
    participant MySQL
    User->>Angular: Submit register form
    Angular->>RegistrationController: POST /api/auth/register
    RegistrationController->>AuthService: register customer
    AuthService->>MySQL: Save CUSTOMER with PENDING status
    MySQL-->>AuthService: Saved
    AuthService-->>Angular: Waiting approval message
```

## Login Flow

```mermaid
sequenceDiagram
    participant User
    participant Angular
    participant AuthController
    participant AuthService
    participant JwtService
    User->>Angular: Enter email/password
    Angular->>AuthController: POST /api/auth/login
    AuthController->>AuthService: login
    AuthService->>AuthService: BCrypt password check
    AuthService->>AuthService: Check active/status
    AuthService->>JwtService: Generate JWT
    AuthController-->>Angular: user + token
```

## Password Reset Flow

```mermaid
sequenceDiagram
    participant User
    participant Angular
    participant PasswordResetController
    participant PasswordResetService
    participant MySQL
    participant Email
    User->>Angular: Enter email
    Angular->>PasswordResetController: POST /api/auth/forgot-password
    PasswordResetService->>MySQL: Save token hash + expiry
    PasswordResetService->>Email: Send or log reset link
    User->>Angular: Open reset link
    Angular->>PasswordResetController: POST /api/auth/reset-password
    PasswordResetService->>MySQL: Update BCrypt password hash
    PasswordResetService->>MySQL: Mark token used
```

## Admin Approval Flow

```mermaid
sequenceDiagram
    participant Admin
    participant Angular
    participant Controller
    participant UserService
    participant MySQL
    Admin->>Angular: Open account approvals
    Angular->>Controller: GET /api/admin/account-approvals/pending
    Controller->>UserService: list pending
    UserService->>MySQL: Find pending users
    Admin->>Angular: Approve or reject
    Angular->>Controller: PATCH approve/reject
    UserService->>MySQL: Update account_status
```

## Security Risks to Remember

- JWT in localStorage has XSS risk.
- Rate limiting is not implemented.
- Account lockout after many failed logins is not implemented.
- Production must use HTTPS.
