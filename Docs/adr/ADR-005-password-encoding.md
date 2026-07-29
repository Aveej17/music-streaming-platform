# ADR-005

## Title

Password hashing strategy

## Decision

Use BCryptPasswordEncoder.

## Reason

- Industry standard
- Adaptive hashing
- Supported by Spring Security

Passwords are never stored in plaintext.