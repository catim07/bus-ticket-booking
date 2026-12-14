# Kiến trúc Hệ thống Đặt Vé Xe Khách (Bus Ticket Booking)

## Tổng quan
Hệ thống gồm 2 phần chính:
- **Frontend**: Next.js (App Router, TypeScript, Bootstrap 5) phục vụ giao diện người dùng và trang quản trị.
- **Backend**: Spring Boot 4.2 (Java 21+, Modular Monolith) kết hợp PostgreSQL 16 (Flyway) và Redis 7.

## Sơ đồ kiến trúc
```mermaid
flowchart LR
  User[Trình duyệt] --> FE[Next.js Frontend :3000]
  FE --> BE[Spring Boot API :8080]
  BE --> PG[(PostgreSQL 16)]
  BE --> RD[(Redis 7 - Seat Lock & Rate Limit)]
```

