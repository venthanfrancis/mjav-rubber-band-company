# API Smoke Tests

Use these commands to quickly check the backend API during local development.

The examples assume the backend is running at:

```text
http://localhost:8080
```

## Health Check

```powershell
curl.exe http://localhost:8080/api/health
```

Actuator health endpoint:

```powershell
curl.exe http://localhost:8080/actuator/health
```

## Public Products

```powershell
curl.exe http://localhost:8080/api/products
```

Single product:

```powershell
curl.exe http://localhost:8080/api/products/dc-rubber-band
```

## Login

```powershell
curl.exe -X POST http://localhost:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d "{\"email\":\"admin@mjav.ca\",\"password\":\"your-password\"}"
```

Copy the `token` value from the response for protected requests.

## Submit Public Enquiry

```powershell
curl.exe -X POST http://localhost:8080/api/enquiries `
  -H "Content-Type: application/json" `
  -d "{
    \"fullName\":\"Raj Kumar\",
    \"companyName\":\"Maple Packaging\",
    \"emailAddress\":\"raj@maplepackaging.ca\",
    \"phoneNumber\":\"4165550199\",
    \"companyType\":\"Wholesaler\",
    \"productsRequired\":\"Natural Rubber Band - 2 tons\",
    \"message\":\"Please share wholesale pricing.\",
    \"productItems\":[
      {
        \"productName\":\"Natural Rubber Band\",
        \"color\":\"Natural\",
        \"size\":\"Large\",
        \"quantity\":\"2 tons\"
      }
    ]
  }"
```

## Admin Enquiries

Replace `TOKEN_HERE` with the JWT token from login:

```powershell
curl.exe http://localhost:8080/api/admin/enquiries `
  -H "Authorization: Bearer TOKEN_HERE"
```

## Customer Profile

Replace `TOKEN_HERE` with a customer JWT token:

```powershell
curl.exe http://localhost:8080/api/customers/me `
  -H "Authorization: Bearer TOKEN_HERE"
```
