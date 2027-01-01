# Hotel Room Booking Management System

[![CI](https://github.com/AAU-CTBE-SiTE/EAD-project-kalkidan-asdesach-ugr-5481-16/actions/workflows/ci.yml/badge.svg)](https://github.com/AAU-CTBE-SiTE/EAD-project-kalkidan-asdesach-ugr-5481-16/actions/workflows/ci.yml)

Enterprise Application Development capstone. Kalkidan Asdesach, UGR/5481/16.

## Architecture

```mermaid
flowchart LR
  B[Browser] --> F[React frontend :3000]
  B --> G[API Gateway :8080]
  G --> A[auth-service] --> ADB[(auth_db)]
  G --> H[hotel-service] --> HDB[(hotel_db)]
  G --> K[booking-service] --> BDB[(booking_db)]
  G --> I[ai-service] --> O[Ollama]
  K -- OpenFeign --> H
  I -- OpenFeign --> H
  I -- OpenFeign --> K
  C[Config Server] --> R[(Config Git repo)]
  E[Eureka] 
  J[Jaeger]
```

All services get settings from the Config Server, register in Eureka and send traces to Jaeger.

## Run
See [DEPLOYMENT.md](DEPLOYMENT.md). Website: http://localhost:3000. API docs: http://localhost:8080/swagger-ui.html

## Test users
| Role | Email | Password |
|---|---|---|
| ADMIN | admin@hotel.local | ADMIN_PASSWORD in your .env |
| RECEPTIONIST | desk@hotel.local | RECEPTIONIST_PASSWORD in your .env |
| GUEST | register on the website | your choice |

## Tracing
![Jaeger trace](docs/screenshots/jaeger.png)

AI tools were used in development, as the course allows.