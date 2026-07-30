# Login API

Authenticate a registered user and return a JWT access token.

---

## Endpoint

```http
POST /api/v1/auth/login
```

---

## Request

### Headers

```http
Content-Type: application/json
```

### Body

```json
{
  "email": "john.doe@example.com",
  "password": "Password@123"
}
```

---

## Validation

| Field | Validation |
|--------|------------|
| email | Required, valid email format |
| password | Required |

---

## Success Response

### Status

```http
200 OK
```

### Body

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

---

## Error Responses

### Invalid Credentials

Returned when:

- Email does not exist
- Password is incorrect

Status

```http
401 Unauthorized
```

Body

```json
{
  "timestamp": "2026-07-30T18:42:11Z",
  "status": 401,
  "errorCode": "INVALID_CREDENTIALS",
  "message": "Invalid email or password.",
  "path": "/api/v1/auth/login"
}
```

---

### Validation Failure

Returned when the request body contains invalid input.

Example:

```json
{
  "email": "abc",
  "password": ""
}
```

Status

```http
400 Bad Request
```

Body

```json
{
  "timestamp": "2026-07-30T18:45:01Z",
  "status": 400,
  "errorCode": "VALIDATION_FAILED",
  "message": "email: must be a well-formed email address",
  "path": "/api/v1/auth/login"
}
```

---

## Authentication Flow

```text
Client
   │
   ▼
POST /api/v1/auth/login
   │
   ▼
Validate Request
   │
   ▼
Find User By Email
   │
   ▼
Verify Password (BCrypt)
   │
   ▼
Generate JWT
   │
   ▼
Return Access Token
```

---

## JWT Payload

The generated access token contains the following claims.

| Claim | Description |
|--------|-------------|
| sub | User ID |
| email | User email |
| iat | Issued at timestamp |
| exp | Expiration timestamp |

---

## Security Considerations

- Passwords are never returned in API responses.
- Passwords are compared using BCrypt.
- Authentication failures always return the same error message.
- The API never reveals whether the email or password was incorrect.
- JWT is digitally signed and expires after the configured duration.

---

## Example cURL

```bash
curl --location 'http://localhost:8080/api/v1/auth/login' \
--header 'Content-Type: application/json' \
--data-raw '{
    "email":"john.doe@example.com",
    "password":"Password@123"
}'
```

---

## Example Success Response

```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

---

## Notes

- A valid JWT access token must be included in the `Authorization` header when accessing protected endpoints.

Example:

```http
Authorization: Bearer <access-token>
```

This API is part of the **Identity Module** and serves as the entry point for authenticating users before accessing protected resources.