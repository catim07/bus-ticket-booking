# Bus Ticket Booking System (Hệ thống Đặt Vé Xe Khách)

![CI](https://github.com/catim07/bus-ticket-booking/actions/workflows/ci.yml/badge.svg)

> **English Summary**: Full-stack Bus Ticket Booking System upgraded from an OJT static front-end project into **Next.js (App Router, TypeScript)** + **Spring Boot (Java 21+, Modular Monolith)** + **PostgreSQL 16** + **Redis 7**, featuring Redis + DB double-booking prevention, idempotent sandbox payment webhooks, RBAC/IDOR protection, and Testcontainers integration tests.

## Nguồn gốc dự án
Dự án này được nâng cấp từ dự án front-end nhóm OJT (`ojt-k24hcm-a-group-3-datvexe`, HTML/CSS/JS thuần + JSON tĩnh). Toàn bộ phần chuyển đổi sang **Next.js App Router** và hệ thống **Backend Spring Boot + PostgreSQL + Redis** là phần bổ sung mới.

## Kiến trúc
```mermaid
flowchart LR
  User[Trình duyệt] --> FE[Next.js :3000]
  FE --> BE[Spring Boot :8080]
  BE --> PG[(PostgreSQL 16)]
  BE --> RD[(Redis 7)]
```

## Chạy dự án trong 3 lệnh (Windows PowerShell)
```powershell
git clone https://github.com/catim07/bus-ticket-booking.git
cd bus-ticket-booking
docker compose up --build
```
- Frontend: `http://localhost:3000`
- Backend Swagger UI: `http://localhost:8080/swagger-ui/index.html`
- Healthcheck: `http://localhost:8080/actuator/health`

## Công nghệ sử dụng
| Thành phần | Công nghệ |
|---|---|
| Frontend | Next.js 16 (App Router), TypeScript, Bootstrap 5, Font Awesome |
| Backend | Spring Boot 4.2, Java 21+, Spring Security (JWT + BCrypt), Flyway |
| Database & Cache | PostgreSQL 16, Redis 7 |
| Testing | JUnit 5, Testcontainers (PostgreSQL + Redis), Vitest, Testing Library, Playwright |

## Giới hạn đã biết
- **Thanh toán**: Sử dụng cổng thanh toán **Sandbox tự dựng** (`SandboxPaymentProvider`) để mô phỏng luồng thanh toán và webhook HMAC, không kết nối cổng thanh toán thật.
- **Dữ liệu seed**: Dữ liệu nhà xe, tuyến đường, bến xe, chuyến xe trong `V2__seed_sample_data.sql` là **dữ liệu mẫu** phục vụ demo và kiểm thử.

## Tài liệu thiết kế
- [Kiến trúc hệ thống](docs/ARCHITECTURE.md)
- [ADR-001: Khóa ghế Redis + DB](docs/adr/001-redis-db-seat-lock.md)
- [ADR-002: Webhook Idempotent](docs/adr/002-idempotent-webhook.md)
- [ADR-003: Modular Monolith](docs/adr/003-modular-monolith.md)

