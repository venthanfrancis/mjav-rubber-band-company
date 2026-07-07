# Deployment Plan

## Deployment Goal

The project is planned to be hosted on AWS after the frontend, backend, database, and security features are completed.

## Planned AWS Services

## Frontend

The Angular frontend can be hosted with:

- Amazon S3
- Amazon CloudFront

S3 stores the static frontend files. CloudFront provides faster global delivery and HTTPS support.

## Backend

The Spring Boot backend can be hosted with one of these options:

- AWS Elastic Beanstalk
- Amazon ECS
- Amazon EC2

For this project, Elastic Beanstalk is a practical first option because it is simpler for deploying a Spring Boot application.

## Database

The MySQL database can be hosted with:

- Amazon RDS for MySQL

RDS is preferred over installing MySQL manually on a server because it supports managed backups, monitoring, and easier maintenance.

## Logs And Monitoring

Monitoring can use:

- Amazon CloudWatch
- Spring Boot Actuator
- Structured application logs

## Deployment Phases

1. Complete Angular frontend.
2. Build Spring Boot backend.
3. Connect backend to MySQL.
4. Add authentication and role-based authorization.
5. Test the full business flow locally.
6. Build Angular production files.
7. Deploy frontend to S3 and CloudFront.
8. Deploy backend to AWS.
9. Deploy MySQL database using RDS.
10. Configure environment variables and monitoring.

## Important Deployment Notes

- Do not commit real passwords, database URLs, or AWS keys.
- Use environment variables for secrets.
- Keep frontend and backend deployment steps documented.
- Test role-based access before making the project public.
