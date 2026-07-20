# AWS Deployment Checklist

Use this checklist when preparing the MJAV Rubber Band Manufacture website for AWS hosting.

## 1. Domain

- [ ] Choose the final domain name.
- [ ] Buy the domain from Route 53 or another registrar.
- [ ] Decide the main public URL, for example `https://www.mjavrubberbands.com`.
- [ ] Decide whether the root domain should redirect to `www`.
- [ ] Create an email sender address, for example `no-reply@mjav.ca`.

## 2. Frontend Hosting

- [ ] Build the Angular frontend.
- [ ] Create an S3 bucket for the frontend files.
- [ ] Upload the Angular `browser` build output to S3.
- [ ] Create a CloudFront distribution.
- [ ] Set `index.html` as the default root object.
- [ ] Configure SPA fallback so Angular routes work after refresh.
- [ ] Add HTTPS certificate through AWS Certificate Manager.
- [ ] Connect the domain to CloudFront.

## 3. Backend Hosting

- [ ] Build the Spring Boot JAR.
- [ ] Choose backend hosting service.
- [ ] Start with Elastic Beanstalk for simpler deployment.
- [ ] Create backend environment.
- [ ] Upload the backend JAR.
- [ ] Set backend port to `8080`.
- [ ] Confirm `/actuator/health` works.
- [ ] Connect backend logs to CloudWatch.

## 4. Database

- [ ] Create Amazon RDS for MySQL.
- [ ] Create production database name: `mjav_rubber_band_company`.
- [ ] Create production database username.
- [ ] Create strong production database password.
- [ ] Restrict RDS access to the backend security group.
- [ ] Enable automatic backups.
- [ ] Enable storage autoscaling.
- [ ] Confirm Flyway migrations run on backend startup.

## 5. Environment Variables

Set these in the backend hosting environment:

- [ ] `SPRING_PROFILES_ACTIVE=prod`
- [ ] `MJAV_DB_URL`
- [ ] `MJAV_DB_USERNAME`
- [ ] `MJAV_DB_PASSWORD`
- [ ] `MJAV_JWT_SECRET`
- [ ] `MJAV_CORS_ALLOWED_ORIGINS`
- [ ] `MJAV_MAIL_ENABLED`
- [ ] `MJAV_MAIL_HOST`
- [ ] `MJAV_MAIL_PORT`
- [ ] `MJAV_MAIL_USERNAME`
- [ ] `MJAV_MAIL_PASSWORD`
- [ ] `MJAV_MAIL_FROM`
- [ ] `MJAV_PASSWORD_RESET_URL`

Do not store production values in Git.

## 6. Email

- [ ] Choose email provider.
- [ ] Use Amazon SES for AWS-native email.
- [ ] Verify sender email or domain in SES.
- [ ] Move SES out of sandbox if sending to real customers.
- [ ] Configure SMTP credentials.
- [ ] Test forgot password email.
- [ ] Test account approval email.
- [ ] Test account rejection email.

## 7. Security

- [ ] Use HTTPS only.
- [ ] Use a long production JWT secret.
- [ ] Restrict CORS to real frontend domains.
- [ ] Restrict RDS security group to backend only.
- [ ] Do not expose database publicly unless temporary setup requires it.
- [ ] Confirm admin APIs require `ADMIN` or `STAFF`.
- [ ] Confirm customer APIs require `CUSTOMER`.
- [ ] Confirm customers cannot see another customer's data.

## 8. Deployment Artifacts

Generate the deployable ZIP files:

```powershell
cd D:\Portfolio\MJAV\rubber-band-company
powershell -NoProfile -ExecutionPolicy Bypass -File scripts\package-deployment-artifacts.ps1
```

Expected output:

```text
deployment/packages/package-YYYYMMDDHHMMSS/frontend-browser.zip
deployment/packages/package-YYYYMMDDHHMMSS/backend-jar.zip
```

## 9. Post-Deployment Testing

- [ ] Open the live public website.
- [ ] Test Home, About Us, Products, Industries, Enquiry, and Contact Us.
- [ ] Test product detail pages.
- [ ] Submit a public enquiry.
- [ ] Register a new customer account.
- [ ] Confirm pending customer cannot log in.
- [ ] Approve the customer from admin panel.
- [ ] Confirm approved customer can log in.
- [ ] Test forgot password.
- [ ] Test quotation, order, invoice, and support flows.
- [ ] Check backend logs in CloudWatch.

## 10. Go-Live Notes

- [ ] Keep local test passwords out of production.
- [ ] Create a real admin account for production.
- [ ] Disable local seed users in production.
- [ ] Keep generated deployment ZIPs out of Git.
- [ ] Save production credentials in AWS environment settings or Secrets Manager.
