# ChatGPT Session Record — Incubyte Assessment

## Overview
This document records the initial AI-assisted development phase using ChatGPT for the Incubyte Event Ticket Booking System.

## Contributions by ChatGPT
1. **Domain Modeling & Entities**: Designed `User`, `Event`, and `Booking` MongoDB entity models with appropriate annotations (`@Document`, `@Id`, `@Indexed`, `@Field`).
2. **Repositories & DTOs**: Created repository interfaces (`UserRepository`, `EventRepository`, `BookingRepository`) and DTOs for authentication, events, and bookings.
3. **Exception Handling**: Implemented standard exceptions (`ResourceNotFoundException`, `BadRequestException`, `DuplicateResourceException`, etc.) and `GlobalExceptionHandler`.
4. **Authentication Service & JWT Service (TDD)**:
   - Implemented `AuthService` with BCrypt password hashing and duplicate email validation.
   - Implemented `JwtService` for token generation and signature validation using JJWT 0.12.6.
   - Authored unit tests (`AuthServiceTest`, `JwtServiceTest`).

## AI Co-Author Attribution
Commits created during this phase include the required co-author trailer:
```
Co-authored-by: ChatGPT <AI@users.noreply.github.com>
```
