<div align="center">

# 🚌 Bus Ticket Booking System
### Hệ thống Đặt Vé Xe Khách Trực Tuyến (Full-Stack)

[![CI](https://github.com/catim07/bus-ticket-booking/actions/workflows/ci.yml/badge.svg)](https://github.com/catim07/bus-ticket-booking/actions/workflows/ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Next.js](https://img.shields.io/badge/Next.js-16-black?logo=next.js)](https://nextjs.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-4169E1?logo=postgresql&logoColor=white)](https://www.postgresql.org/)
[![Redis](https://img.shields.io/badge/Redis-7-DC382D?logo=redis&logoColor=white)](https://redis.io/)

> **English Summary**: Production-ready **Bus Ticket Booking System** upgraded from an OJT static front-end project into **Next.js (App Router, TypeScript)** + **Spring Boot (Java 21+, Modular Monolith)** + **PostgreSQL 16** + **Redis 7**, featuring Redis + DB double-booking prevention, idempotent sandbox payment webhooks, RBAC/IDOR protection, and Testcontainers integration tests.

</div>

---

## 📌 Mục lục
- [Nguồn gốc dự án](#-nguồn-gốc-dự-án)
- [Kiến trúc hệ thống](#-kiến-trúc-hệ-thống)
- [Tính năng chính](#-tính-năng-chính)
- [Chạy dự án trong 3 lệnh](#-chạy-dự-án-trong-3-lệnh)
- [Công nghệ sử dụng](#-công-nghệ-sử-dụng)
- [Quyết định thiết kế & Tài liệu](#-quyết-định-thiết-kế--tài-liệu)
- [API chính](#-api-chính)
- [Giới hạn đã biết](#-giới-hạn-đã-biết)

---

## 🌱 Nguồn gốc dự án
Dự án được nâng cấp từ đồ án front-end nhóm OJT (`ojt-k24hcm-a-group-3-datvexe`, HTML/CSS/JS thuần + JSON tĩnh + LocalStorage). Toàn bộ phần chuyển đổi sang **Next.js App Router (TypeScript)** và hệ thống **Backend Spring Boot + PostgreSQL + Redis** là phần thiết kế và xây dựng mới.

---

## 🏗 Kiến trúc hệ thống

```mermaid
flowchart LR
  User[Trình duyệt / Client] --> FE[Next.js Frontend :3000]
  FE -->|REST API + HttpOnly Cookie| BE[Spring Boot Modular Monolith :8080]
  BE -->|JPA + Flyway| PG[(PostgreSQL 16)]
  BE -->|Seat Lock TTL + Rate Limit| RD[(Redis 7)]
  BE -->|PaymentProvider| SBX[Sandbox Payment Provider]
```

---

## ✨ Tính năng chính
- **Tìm kiếm & Đặt vé**: Lọc chuyến theo điểm đi, điểm đến, ngày, nhà xe, loại ghế, khoảng giá; sơ đồ chọn ghế trực quan, tính tiền tự động.
- **Chống đặt trùng (Double-Booking Prevention)**: Khóa ghế tạm thời bằng Redis `SET NX` (TTL cấu hình được) kết hợp partial unique index `uq_booking_items_active_seat(trip_id, seat_no) WHERE active = TRUE` tại PostgreSQL.
- **Thanh toán Sandbox & Webhook Idempotent**: Cổng thanh toán mô phỏng sau interface `PaymentProvider`, xác thực chữ ký HMAC-SHA256, chống xử lý lặp qua `idempotency_key` trong `payment_events`, và đánh dấu đối soát (`needs_reconciliation`) nếu webhook tới trễ sau khi hết hạn giữ chỗ.
- **Bảo mật & Phân quyền**: JWT truy cập ngắn hạn + Refresh Token xoay vòng (lưu hash SHA-256), mật khẩu băm BCrypt, rate limit đăng nhập bằng Redis, phân quyền `CUSTOMER` / `OPERATOR` / `ADMIN` và kiểm tra chống IDOR trên mọi endpoint.
- **Tra cứu vé & Quản trị**: Tra cứu vé theo mã vé + SĐT/Email; trang quản trị nhà xe, bến xe, tuyến đường, chuyến xe và booking.

---

## 🖼 Thư viện ảnh (chụp từ bản đang chạy)

| Trang chủ (Desktop 1440px) | Đặt vé & Lọc chuyến (Desktop 1440px) |
|---|---|
| ![Home 1440](docs/screenshots/home-1440.png) | ![Booking 1440](docs/screenshots/booking-1440.png) |

| Tra cứu vé (Desktop 1440px) | Trang chủ (Mobile 390px) |
|---|---|
| ![Ticket Check 1440](docs/screenshots/ticket-check-1440.png) | ![Home 390](docs/screenshots/home-390.png) |

---

## 🚀 Chạy dự án trong 3 lệnh

Yêu cầu: **Docker Desktop** đang chạy.

```powershell
git clone https://github.com/catim07/bus-ticket-booking.git
cd bus-ticket-booking
docker compose up --build
```

Sau khi khởi động xong:
- **Frontend**: `http://localhost:3000`
- **Backend Swagger UI**: `http://localhost:18080/swagger-ui/index.html`
- **Healthcheck**: `http://localhost:18080/actuator/health`
- **PostgreSQL**: `localhost:15432` | **Redis**: `localhost:16379` (có thể đổi qua `.env`)

---

## 🛠 Công nghệ sử dụng

| Thành phần | Công nghệ |
|---|---|
| **Frontend** | Next.js 16 (App Router), TypeScript strict, Bootstrap 5, Font Awesome |
| **Backend** | Spring Boot 4.2, Java 21+, Spring Security (JWT + BCrypt), Flyway, Actuator, OpenAPI |
| **Database & Cache** | PostgreSQL 16, Redis 7 |
| **Testing** | JUnit 5, Testcontainers (PostgreSQL + Redis), Vitest, Testing Library, Playwright |
| **DevOps & CI** | Docker multi-stage (non-root), Docker Compose, GitHub Actions |

---

## 📐 Quyết định thiết kế & Tài liệu
- [Kiến trúc hệ thống](docs/ARCHITECTURE.md)
- [ADR-001: Khóa ghế Redis SET NX + Ràng buộc Unique DB](docs/adr/001-redis-db-seat-lock.md)
- [ADR-002: Webhook thanh toán Idempotent & Đối soát trễ](docs/adr/002-idempotent-webhook.md)
- [ADR-003: Kiến trúc Modular Monolith](docs/adr/003-modular-monolith.md)

---

## 🔌 API chính
Tài liệu đầy đủ tại `/swagger-ui/index.html` khi chạy backend:
- `POST /api/v1/auth/register`, `POST /api/v1/auth/login`, `POST /api/v1/auth/refresh`
- `GET /api/v1/trips`, `GET /api/v1/trips/{id}`
- `POST /api/v1/bookings`, `GET /api/v1/bookings/my`, `POST /api/v1/bookings/{id}/cancel`
- `POST /api/v1/payments`, `POST /api/v1/payments/sandbox/confirm`, `POST /api/v1/payments/webhook`
- `POST /api/v1/tickets/check`
- `GET /api/v1/admin/**`, `PUT /api/v1/admin/bus-companies/{id}`

---

## ⚠️ Giới hạn đã biết
- **Thanh toán**: Sử dụng cổng thanh toán **Sandbox tự dựng** (`SandboxPaymentProvider`) để mô phỏng luồng thanh toán và webhook HMAC, không kết nối cổng thanh toán thật.
- **Dữ liệu seed**: Dữ liệu nhà xe, tuyến đường, bến xe, chuyến xe trong `V2__seed_sample_data.sql` là **dữ liệu mẫu** phục vụ demo và kiểm thử.

---

## 📄 Giấy phép
Phát hành theo giấy phép [MIT](LICENSE).
