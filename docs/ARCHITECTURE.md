# Architecture

## Problem and solution
Manual hotel reservation handling causes double bookings and unclear booking status.
This system lets guests search and book rooms, staff run the stay lifecycle,
administrators manage inventory, and an AI assistant answer from live data.

Scope: one hotel, prices in ETB, payment at the hotel, maximum stay 14 nights.

## Roles
| Role | Abilities |
|---|---|
| GUEST | Register, search, book, view and cancel own bookings, use assistant |
| RECEPTIONIST | View all bookings, confirm, check in, check out, cancel, no-show |
| ADMIN | All staff actions, manage room types, rooms, amenities, staff |

## Components
```mermaid
flowchart LR
  B[Browser] --> FE[frontend 3000]
  B --> GW[api-gateway 8080]
  GW --> AUTH[auth-service 8081]
  GW --> HOTEL[hotel-service 8082]
  GW --> BOOK[booking-service 8083]
  GW --> AI[ai-service 8084]
  BOOK -->|Feign| HOTEL
  AI -->|Feign with caller JWT| BOOK
  AI -->|Feign| HOTEL
  AI --> OLL[Ollama]
  AUTH --> ADB[(auth_db)]
  HOTEL --> HDB[(hotel_db)]
  BOOK --> BDB[(booking_db)]
```
Infrastructure: config-server 8888 (GitHub config repo), Eureka 8761, Jaeger 16686.

## Booking lifecycle
```mermaid
stateDiagram-v2
  [*] --> PENDING
  PENDING --> CONFIRMED
  PENDING --> CANCELLED
  CONFIRMED --> CHECKED_IN
  CONFIRMED --> CANCELLED
  CONFIRMED --> NO_SHOW
  CHECKED_IN --> CHECKED_OUT
```
Guests may cancel their own booking before the check-in date. Invalid transitions
return HTTP 409. A PostgreSQL exclusion constraint prevents overlapping bookings
of one room while status is PENDING, CONFIRMED or CHECKED_IN.

## Data
```mermaid
erDiagram
  ROOM_TYPE ||--o{ ROOM : has
  ROOM_TYPE }o--o{ AMENITY : offers
  BOOKING ||--|{ BOOKING_STATUS_HISTORY : records
```
| Database | Tables and main fields |
|---|---|
| auth_db | app_user(email, password_hash, full_name, phone, role, enabled) |
| hotel_db | room_type(name, capacity, nightly_price), room(room_number, floor, operational_status), amenity(name), room_type_amenity |
| booking_db | booking(reference, guest_id, room_id, check_in, check_out, guests, total_price, status, version), booking_status_history(from_status, to_status, changed_by, changed_at) |

Ids pointing to another service are plain values, not foreign keys.

## API (through the Gateway, prefix /api)
| Endpoints | Access |
|---|---|
| POST /auth/register, /auth/login | Public |
| GET /auth/me | Signed in |
| GET, POST /users | ADMIN |
| GET /room-types, /amenities | Public |
| POST, PUT /room-types, /rooms; POST /amenities | ADMIN |
| GET /availability | Signed in |
| POST /bookings | GUEST |
| GET /bookings, /bookings/{id}; POST /bookings/{id}/cancel | Owner or staff |
| POST /bookings/{id}/confirm, check-in, check-out, no-show | Staff |
| POST /ai/chat | Signed in |

## Security and failures
RS256 JWT signed only by auth-service, BCrypt, role and ownership checks in each
service, CORS only at the Gateway, secrets from environment variables, ProblemDetail
errors. booking-service uses timeouts and a circuit breaker and returns 503 if
hotel-service is down.

## AI
Spring AI tool calling with Ollama (qwen3:4b). Tools: searchAvailableRooms,
getMyBookings, getBookingDetails, getRoomTypeDetails. Tools are read-only and take
no user id; identity comes from the forwarded JWT. Model timeout returns 503.

## Decisions
1. Four business services for clear ownership and isolated AI failures.
2. Guests book a room type; the system assigns a room.
3. Database exclusion constraint against double booking.
4. RS256 so other services can verify but not sign tokens.
5. React with Vite; Spring Boot 4.1.
