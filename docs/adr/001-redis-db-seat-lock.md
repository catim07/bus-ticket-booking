# ADR-001: Khóa ghế bằng Redis SET NX + Ràng buộc Unique DB

## Bối cảnh
Nhiều người dùng có thể chọn và giữ cùng một ghế trên cùng chuyến xe tại cùng thời điểm.

## Quyết định
Sử dụng Redis `SET NX` với TTL cấu hình được (`SEAT_HOLD_MINUTES=10`) làm lớp khóa nhanh đầu tiên, kết hợp partial unique index `uq_booking_items_active_seat(trip_id, seat_no) WHERE active = TRUE` ở PostgreSQL làm chốt chặn cuối cùng.

## Hệ quả
Đảm bảo không bao giờ xảy ra double-booking ngay cả khi Redis hết hạn hoặc có tranh chấp đồng thời cao.

