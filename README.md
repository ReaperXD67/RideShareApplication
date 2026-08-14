<div align="center">

![RideShare Application — animated project overview](./docs/assets/readme/rideshareapplication-hero.svg)

</div>

[![Java](https://img.shields.io/badge/Java-17+-ed8b00?logo=openjdk&logoColor=white)](./pom.xml)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3-6db33f?logo=springboot&logoColor=white)](./src)
[![MongoDB](https://img.shields.io/badge/data-MongoDB-47a248?logo=mongodb&logoColor=white)](./pom.xml)
[![JWT](https://img.shields.io/badge/auth-JWT-111827?logo=jsonwebtokens)](./src/main/java/org/example/rideshare/config)

**A compact ride lifecycle API with explicit passenger/driver permissions.**

Passengers can request and inspect rides; drivers can see pending requests and accept them. Spring Security and JWT authentication protect the workflow, while validation and a global exception boundary keep API errors consistent.

## State and access model

```mermaid
stateDiagram-v2
  [*] --> REQUESTED: passenger requests
  REQUESTED --> ACCEPTED: driver accepts
  ACCEPTED --> COMPLETED: participant completes
```

| Actor | Allowed flow |
|---|---|
| Passenger (`ROLE_USER`) | Register, sign in, request a ride, list own rides, complete an accepted ride |
| Driver (`ROLE_DRIVER`) | Register, sign in, list pending requests, accept a ride, complete an accepted ride |

## Run locally

Prerequisites: Java 17+, Maven, and MongoDB on `localhost:27017`.

```bash
git clone https://github.com/ReaperXD67/RideShareApplication.git
cd RideShareApplication
mvn clean test
mvn spring-boot:run
```

The API starts on `http://localhost:8081`.

## API surface

| Method | Endpoint | Access | Purpose |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register passenger or driver |
| `POST` | `/api/auth/login` | Public | Return a JWT |
| `POST` | `/api/v1/rides` | Passenger | Request a ride |
| `GET` | `/api/v1/user/rides` | Passenger | List the caller’s rides |
| `GET` | `/api/v1/driver/rides/requests` | Driver | List pending requests |
| `POST` | `/api/v1/driver/rides/{id}/accept` | Driver | Accept a request |
| `POST` | `/api/v1/rides/{id}/complete` | Authenticated participant | Complete a ride |

Send authenticated requests with `Authorization: Bearer <token>`.

## Repository map

```text
controller/   HTTP and authorization boundary
service/      ride and identity business rules
repository/   MongoDB persistence
config/       JWT filter and Spring Security policy
dto/          request/response contracts
exception/    stable API error mapping
```

## Production gaps

This is a backend design exercise. It does not yet provide geospatial driver matching, pricing, idempotency keys, payment capture, trip telemetry, or production-grade token rotation.
