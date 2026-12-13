# Event Ticket Booking System — Incubyte Assessment

A full-stack Event Ticket Booking System built with **Spring Boot**, **MongoDB**, **React.js (Vite)**, and **Tailwind CSS**.

---

## 1. Project Overview

The Event Ticket Booking System allows users to register, log in, browse upcoming events, search and filter events dynamically, book tickets with automatic seat reduction and atomic concurrency protection, and cancel bookings with seat restoration. Admins can manage events (create, update, delete, add seats).

---

## 2. Key Features

- **Authentication & Authorization**: Secure registration and login using Spring Security, BCrypt password hashing, and JWT (JSON Web Tokens). Role-based access control (`USER` and `ADMIN`).
- **Event Management (Admin)**: Create, update, delete events, and add available seats. Prevents deletion of events with existing confirmed bookings.
- **Event Discovery & Dynamic Search**: Browse upcoming events sorted by date. Dynamic multi-criteria search combining name, venue, category, date range, and price range.
- **Ticket Booking & Concurrency Safety**: Secure ticket booking using `BigDecimal` pricing and atomic MongoDB conditional updates (`findAndModify`) to prevent overselling.
- **Booking Cancellation**: Users can cancel eligible bookings before event start with automatic seat restoration.
- **Responsive React Frontend**: Built with React, Vite, TypeScript, and Tailwind CSS. Features protected routes, role-based navigation, and Axios interceptors for JWT bearer tokens.

---

## 3. Technology Stack

- **Backend**: Java 21, Spring Boot 4.2, Spring Security, Spring Data MongoDB, JJWT 0.12.6, Lombok, Maven.
- **Database**: MongoDB.
- **Frontend**: React.js 19, Vite, TypeScript, Tailwind CSS, Lucide Icons, React Router.
- **Testing**: JUnit 5, Mockito.

---

## 4. Project Architecture

```text
event-ticket-booking/
├── src/main/java/com/incubyte/eventbooking/
│   ├── config/          # Security & CORS configuration
│   ├── controller/      # AuthController, EventController, BookingController
│   ├── dto/             # Request & Response DTOs (Auth, Event, Booking)
│   ├── entity/          # User, Event, Booking MongoDB documents
│   ├── enums/           # Role, BookingStatus
│   ├── exception/       # Global exception handler & custom exceptions
│   ├── repository/      # Spring Data MongoDB repositories
│   ├── security/        # JwtService, JwtAuthenticationFilter
│   └── service/         # AuthService, EventService, BookingService
├── frontend/            # React + Vite + Tailwind CSS SPA
└── prompts/             # AI interaction session records
```

---

## 5. Setup & Configuration

### Prerequisites
- Java 21 JDK
- Node.js (v18+) & npm
- MongoDB running locally on port `27017` (or connection URI configured)

### Backend Setup
1. Configure environment variables (or rely on application defaults):
   ```powershell
   $env:JWT_SECRET="dGhpcy1pcy1hLXNlY3VyZS1iYXNlNjQtZW5jb2RlZC1zZWNyZXQta2V5LWZvci10ZXN0aW5nLXJlcXVpcmVtZW50cw=="
   ```
2. Run the Spring Boot application using Maven Wrapper:
   ```powershell
   .\mvnw.cmd spring-boot:run
   ```
   The backend will run on `http://localhost:8080`.

### Frontend Setup
1. Navigate to the frontend directory and install dependencies:
   ```powershell
   cd frontend
   npm install
   ```
2. Run the development server:
   ```powershell
   npm run dev
   ```
   The frontend will run on `http://localhost:5173`.

---

## 6. API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| POST | `/api/auth/register` | Public | Register new user |
| POST | `/api/auth/login` | Public | Authenticate user & get JWT |
| GET | `/api/events` | Authenticated | List upcoming events |
| GET | `/api/events/search` | Authenticated | Search events with filters |
| POST | `/api/events` | Admin | Create a new event |
| PUT | `/api/events/{id}` | Admin | Update an event |
| DELETE | `/api/events/{id}` | Admin | Delete an event |
| POST | `/api/events/{id}/add-seats` | Admin | Add available seats |
| POST | `/api/events/{id}/book` | Authenticated | Book tickets for an event |
| GET | `/api/bookings/me` | Authenticated | Get logged-in user's bookings |
| POST | `/api/bookings/{id}/cancel` | Authenticated | Cancel a booking |

---

## 7. Testing Instructions & Results

Run the backend unit and integration test suite using Maven:
```powershell
.\mvnw.cmd test
```

### Actual Test Results
```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.incubyte.eventbooking.EventTicketBookingApplicationTests
[INFO] Running com.incubyte.eventbooking.security.JwtServiceTest
[INFO] Running com.incubyte.eventbooking.service.AuthServiceTest
[INFO] Running com.incubyte.eventbooking.service.BookingServiceTest
[INFO] Running com.incubyte.eventbooking.service.EventServiceTest
[INFO] 
[INFO] Results:
[INFO] Tests run: 33, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] BUILD SUCCESS
```

---

## 8. AI Usage Disclosure

This project was developed with transparent AI assistance:
- **ChatGPT**: Contributed to initial domain modeling (Entities, DTOs, Repositories, Exceptions), and the initial implementation of `AuthService` and `JwtService` following TDD.
- **Gemini / Gemini CLI**: Contributed to the security wiring (`SecurityConfig`, `JwtAuthenticationFilter`, `AuthController`), Event Management (`EventService`, `EventController`), Booking & Cancellation (`BookingService`, `BookingController`), atomic concurrency controls, comprehensive unit tests, and the complete React TypeScript Tailwind CSS frontend.
- **Developer (Anushka Gupta)**: Personally reviewed, tested, verified, and orchestrated all architecture decisions, bug fixes, and test validations.
