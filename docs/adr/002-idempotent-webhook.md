# ADR-002: Webhook thanh toán Idempotent và Đối soát trễ

## Bối cảnh
Cổng thanh toán có thể gửi lặp webhook nhiều lần hoặc gửi trễ sau khi thời gian giữ chỗ đã hết hạn.

## Quyết định
Lưu `idempotency_key` (unique) vào bảng `payment_events` (append-only) và xác thực chữ ký HMAC-SHA256. Nếu webhook tới khi booking không còn ở trạng thái `HOLD`, đánh dấu `needs_reconciliation = true` thay vì bán ghế 2 lần.

