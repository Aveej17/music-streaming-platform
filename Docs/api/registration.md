# Registration API

## Endpoint

POST /api/v1/auth/register

## Request

```json
{
  "displayName": "Jeeva",
  "email": "jeeva@gmail.com",
  "password": "Password@123"
}
```

---

## Response

HTTP 201

```json
{
  "id": "...",
  "displayName": "Jeeva",
  "email": "jeeva@gmail.com"
}
```

---

## Validation

- Email unique
- Email valid
- Password strong
- Display name mandatory

---

## Errors

400 Invalid Request

409 Email Already Exists