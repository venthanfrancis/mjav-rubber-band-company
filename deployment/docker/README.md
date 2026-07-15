# Docker Development Setup

This folder contains optional Docker configuration for local development.

Docker is not required if you already have MySQL installed locally. It is useful when setting up the project on a new machine or when you want an isolated database.

## Build Frontend Docker Image

From the frontend folder:

```powershell
cd frontend/mjav-website
docker build -t mjav-website:local .
```

The frontend image builds Angular with Node.js 22 and serves the compiled files with Nginx.

## Run Frontend Container

```powershell
docker run --rm -p 8081:80 mjav-website:local
```

Open:

```text
http://localhost:8081
```

## Start Local MySQL

From the project root:

```powershell
docker compose -f deployment/docker/docker-compose.mysql.yml up -d
```

The container creates:

```text
Database: mjav_rubber_band_company
Username: mjav_app
Password: mjav_local_password
Host port: 3307
```

## Backend Environment Variables

When using this Docker database, start the backend with:

```powershell
$env:MJAV_DB_URL="jdbc:mysql://localhost:3307/mjav_rubber_band_company?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
$env:MJAV_DB_USERNAME="mjav_app"
$env:MJAV_DB_PASSWORD="mjav_local_password"
$env:MJAV_JWT_SECRET="replace-with-a-long-random-secret-at-least-32-characters"
$env:MJAV_SEED_LOCAL_USERS="true"
$env:MJAV_ADMIN_PASSWORD="Admin@12345"
$env:MJAV_CUSTOMER_PASSWORD="Customer@12345"
```

Then run:

```powershell
cd backend/mjav-api
mvn spring-boot:run
```

## Stop Local MySQL

```powershell
docker compose -f deployment/docker/docker-compose.mysql.yml down
```

To remove the database volume too:

```powershell
docker compose -f deployment/docker/docker-compose.mysql.yml down -v
```

## Build Backend Docker Image

From the backend folder:

```powershell
cd backend/mjav-api
docker build -t mjav-api:local .
```

The backend image uses Java 21 and runs with the Spring `prod` profile by default.

## Run Backend Container

If the MySQL compose service is running on host port `3307`, run the backend container with:

```powershell
docker run --rm -p 8080:8080 `
  -e MJAV_DB_URL="jdbc:mysql://host.docker.internal:3307/mjav_rubber_band_company?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC" `
  -e MJAV_DB_USERNAME="mjav_app" `
  -e MJAV_DB_PASSWORD="mjav_local_password" `
  -e MJAV_JWT_SECRET="replace-with-a-long-random-secret-at-least-32-characters" `
  -e MJAV_CORS_ALLOWED_ORIGINS="http://localhost:4200" `
  mjav-api:local
```

Open:

```text
http://localhost:8080/actuator/health
```
