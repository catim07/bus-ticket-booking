# Kịch bản Demo 2 phút (Phỏng vấn)

1. **Khởi động**: `docker compose up -d --build` (Frontend `:3000`, Backend `:18080`).
2. **Tài khoản demo** (dữ liệu mẫu trong `V2__seed_sample_data.sql`):
   - Customer: `customer@example.com` / `Password123!`
   - Operator: `operator@example.com` / `Password123!`
   - Admin: `admin@example.com` / `Password123!`
3. **Luồng chính**:
   - Tìm chuyến trên `/` hoặc `/booking`, chọn ghế trên sơ đồ -> tạo giữ chỗ (Redis `SET NX` + DB).
   - Xác nhận thanh toán sandbox (`/api/v1/payments/sandbox/confirm`) -> nhận mã vé.
   - Tra cứu vé tại `/ticket-check`.
4. **Điểm nhấn kỹ thuật**: Mở `BackendIntegrationTest.java` giải thích test **100 luồng cùng đặt 1 ghế** (chỉ 1 thành công) và **webhook idempotent**.

