# Mini Ride Sharing Backend

This is a Spring Boot application dealing with a simple Ride Sharing system.
It supports Users (Passengers) and Drivers, with JWT Authentication.

## Features
- **User Registration & Login**: JWT-based authentication.
- **Role-based Access**: Separate logic for `ROLE_USER` and `ROLE_DRIVER`.
- **Ride Management**:
  - Users can request rides.
  - Drivers can view and accept requested rides.
  - Rides can be completed by either party.
- **Validation**: Input validation using Jakarta Validation API.
- **Exception Handling**: Standardized error responses.

## Setup & Run
1. **Prerequisites**: Java 17+, Maven, MongoDB (running on localhost:27017).
2. **Build**: `mvn clean install`
3. **Run**: `mvn spring-boot:run`
4. The server runs on `http://localhost:8081`.

## Endpoints

### Authentication (Public)
| Method | Endpoint | Description | Body |
|--------|----------|-------------|------|
| POST | `/api/auth/register` | Register a new user/driver | `{"username": "...", "password": "...", "role": "ROLE_USER"}` |
| POST | `/api/auth/login` | Login and get JWT | `{"username": "...", "password": "..."}` |

### Rides (Protected - Requires Bearer Token)
| Role | Method | Endpoint | Description | Body |
|------|--------|----------|-------------|------|
| USER | POST | `/api/v1/rides` | Request a new ride | `{"pickupLocation": "...", "dropLocation": "..."}` |
| USER | GET | `/api/v1/user/rides` | View my rides | - |
| DRIVER | GET | `/api/v1/driver/rides/requests` | View pending requests | - |
| DRIVER | POST | `/api/v1/driver/rides/{id}/accept` | Accept a ride | - |
| ANY | POST | `/api/v1/rides/{id}/complete` | Complete a ride | - |

## Testing with CURL

### 1. Register User
```bash
curl -X POST http://localhost:8081/api/auth/register \
-H "Content-Type: application/json" \
-d '{"username":"john","password":"1234","role":"ROLE_USER"}'
```

### 2. Login User
```bash
curl -X POST http://localhost:8081/api/auth/login \
-H "Content-Type: application/json" \
-d '{"username":"john","password":"1234"}'
```
*Copy the token from the response.*

### 3. Create Ride
```bash
curl -X POST http://localhost:8081/api/v1/rides \
-H "Authorization: Bearer <TOKEN>" \
-H "Content-Type: application/json" \
-d '{"pickupLocation":"Koramangala","dropLocation":"Indiranagar"}'
```
