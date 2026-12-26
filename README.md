\# Library Management System

EAD Final Capstone: Spring Boot microservices, Spring AI and React.



\## Planned services

\- api-gateway, eureka-server, config-server

\- auth-user-service: login, JWT, roles (ADMIN, LIBRARIAN, MEMBER)

\- catalog-service: books, authors, categories, physical copies

\- loan-service: reservations, borrowing, returns, fines

\- ai-service: assistant that answers from the member's real data



\## Main workflow

Reserve → Ready for pickup → Borrowed → Returned (or Overdue → Fine paid)



\## Architecture

```mermaid

graph LR

&#x20; UI\[React] --> GW\[Gateway]

&#x20; GW --> AUTH\[auth-user] \& CAT\[catalog] \& LOAN\[loan] \& AI\[ai-service]

&#x20; LOAN --> CAT

&#x20; AI --> CAT \& LOAN

&#x20; AI --> OL\[Ollama]

```

Each data service will have its own PostgreSQL database.

Config Server, Eureka and Jaeger support all services.



\## Status

Design and project setup.

