# ADR-003: Kiến trúc Modular Monolith cho Backend

## Bối cảnh
Dự án cần ranh giới nghiệp vụ rõ ràng (auth, catalog, booking, payment, ticket, post, admin) nhưng vẫn dễ triển khai và kiểm thử tích hợp.

## Quyết định
Tổ chức Spring Boot theo Modular Monolith trong một deployable unit duy nhất, tách package theo domain nghiệp vụ.

