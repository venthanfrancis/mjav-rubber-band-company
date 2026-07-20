# 04 - Local Setup and Running

## Simple Explanation

To run the website locally, start three things:

1. MySQL database.
2. Spring Boot backend on port `8080`.
3. Angular frontend on port `4200`.

## Required Software

| Tool | Recommended version | Check command |
|---|---|---|
| Java JDK | 21 | `java -version` |
| Maven | 3.9+ | `mvn -version` |
| Node.js | 22 LTS | `node -v` |
| npm | 10+ | `npm -v` |
| MySQL | Local service or Docker | `netstat -ano | findstr ":3306"` |
| Git | Current version | `git --version` |

## Start MySQL on Windows

Open Administrator PowerShell:

```powershell
net start MySQL97
netstat -ano | findstr ":3306"
```

If your service name is different:

```powershell
Get-Service *mysql*
```

## Start Backend

Open normal PowerShell:

```powershell
cd D:\Portfolio\MJAV\rubber-band-company\backend\mjav-api
$env:MJAV_DB_PASSWORD="your-local-database-password"
$env:MJAV_JWT_SECRET="replace-with-a-long-random-secret-at-least-32-characters"
$env:MJAV_SEED_LOCAL_USERS="true"
$env:MJAV_ADMIN_PASSWORD="example-admin-password"
$env:MJAV_CUSTOMER_PASSWORD="example-customer-password"
mvn spring-boot:run
```

Check:

```text
http://localhost:8080/api/health
http://localhost:8080/actuator/health
```

## Start Frontend

Open another PowerShell:

```powershell
cd D:\Portfolio\MJAV\rubber-band-company\frontend\mjav-website
npm install
npm start
```

Open:

```text
http://localhost:4200
```

## Stop the App

Press `Ctrl + C` in the frontend and backend terminal windows.

## Common Setup Problems

| Problem | Meaning | Fix |
|---|---|---|
| `ENOENT package.json` | npm was run in wrong folder | Go to `frontend/mjav-website` |
| `ECONNREFUSED /api/...` | Backend is not running | Start backend |
| `Access denied` MySQL | Wrong DB credentials | Check env vars and MySQL user |
| Port `4200` busy | Angular already running | Stop old process |
| Port `8080` busy | Spring Boot already running | Stop old Java process |
| Pending user cannot login | Expected behavior | Admin must approve account |

## Local Check Command

```powershell
cd D:\Portfolio\MJAV\rubber-band-company
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\check-project.ps1
```

This runs Git whitespace check, Angular TypeScript check, Angular production build, and backend tests.
