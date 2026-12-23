# Hotel Room Booking Management System

Enterprise Application Development capstone, Addis Ababa University (CTBE, SiTE).
Author: Kalkidan Asdesach (UGR/5481/16)

A microservices system for booking hotel rooms, managing stays, and asking an AI
assistant about rooms and your own bookings.

## Status
Config Server, Eureka, Gateway and hotel-service work locally. Authentication is not yet added.

Run locally (Docker Desktop and a filled .env required):

    .\mvnw.cmd clean verify
    powershell -ExecutionPolicy Bypass -File .\run-dev.ps1

## Planned stack
Java 21, Spring Boot 4.1, Spring Cloud 2025.1, Spring AI 2.0, PostgreSQL, Ollama,
React with Vite and TypeScript, Docker Compose, GitHub Actions.

## Documents
- [Architecture](docs/ARCHITECTURE.md)
- [Roadmap and compliance tracker](docs/ROADMAP.md)
