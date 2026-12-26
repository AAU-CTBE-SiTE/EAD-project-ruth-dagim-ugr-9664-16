# Library Management System

EAD Final Capstone: Spring Boot microservices, Spring AI and React.

## About the project
A library management system where members find and reserve books,
and librarians manage lending from reservation to return.

Planned features:
- Members search the catalog, reserve books and see their loans and fines.
- Librarians manage book copies, hand out reserved books and record returns.
- Admins manage user accounts and roles.
- Late returns are marked overdue and charged a fine.
- An AI assistant answers questions like "Which of my books are due this week?"
  using only that member's own data.

## Planned services
- api-gateway, eureka-server, config-server
- auth-user-service: login, JWT, roles (ADMIN, LIBRARIAN, MEMBER)
- catalog-service: books, authors, categories, physical copies
- loan-service: reservations, borrowing, returns, fines
- ai-service: assistant that answers from the member's real data

## Main workflow
Reserve → Ready for pickup → Borrowed → Returned (or Overdue → Fine paid)

## Architecture
```mermaid
graph LR
  UI[React] --> GW[Gateway]
  GW --> AUTH[auth-user] & CAT[catalog] & LOAN[loan] & AI[ai-service]
  LOAN --> CAT
  AI --> CAT & LOAN
  AI --> OL[Ollama]
```

Each data service will have its own PostgreSQL database.
Config Server, Eureka and Jaeger support all services.

## Status
- [x] Eureka server
- [x] API gateway (registers with Eureka, no routes yet)
- [x] Config server
- [ ] Auth, catalog, loan and AI services
- [ ] Frontend
- [ ] Docker, CI and tracing

## Run what is built so far
Requires Java 21. Run each in its own PowerShell window, Eureka first.

```powershell
cd eureka-server
.\mvnw.cmd spring-boot:run
```

```powershell
cd config-server
.\mvnw.cmd spring-boot:run
```

```powershell
cd api-gateway
.\mvnw.cmd spring-boot:run
```

Eureka dashboard: http://localhost:8761