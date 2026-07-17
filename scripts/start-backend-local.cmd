@echo off
cd /d "%~dp0..\backend\mjav-api"

set "MJAV_DB_PASSWORD=Mjav@12345"
set "MJAV_JWT_SECRET=local-check-secret-value-with-more-than-thirty-two-characters"
set "MJAV_SEED_LOCAL_USERS=true"
set "MJAV_ADMIN_PASSWORD=Admin@12345"
set "MJAV_CUSTOMER_PASSWORD=Customer@12345"

java -jar target\mjav-api-0.0.1-SNAPSHOT.jar
