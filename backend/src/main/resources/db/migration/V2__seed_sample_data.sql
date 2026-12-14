-- DỮ LIỆU MẪU (SAMPLE DATA) DỰA TRÊN DỮ LIỆU TĨNH BAN ĐẦU
INSERT INTO roles (name) VALUES ('CUSTOMER'), ('OPERATOR'), ('ADMIN');

-- Mật khẩu mẫu: Password123! (bcrypt)
INSERT INTO users (email, password_hash, full_name, phone, role_id, bus_company_id)
VALUES
  ('customer@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Nguyễn Văn Khách', '0901234567', 1, NULL),
  ('operator@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Trần Nhà Xe', '0902345678', 2, 1),
  ('admin@example.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Quản Trị Viên', '0903456789', 3, NULL);

INSERT INTO bus_companies (name, address, phone, description, rating)
VALUES
  ('Phương Trang (FUTA)', '80 Trần Hưng Đạo, Quận 1, TP.HCM', '19006067', 'Nhà xe chất lượng cao tuyến liên tỉnh', 4.8),
  ('Thành Bưởi', '266 Lê Hồng Phong, Quận 5, TP.HCM', '19006079', 'Chuyên tuyến TP.HCM - Đà Lạt - Cần Thơ', 4.6),
  ('Kumho Samco', '292 Đinh Bộ Lĩnh, Bình Thạnh, TP.HCM', '19006065', 'Dịch vụ xe khách cao cấp', 4.5);

INSERT INTO stations (name, province, address, description)
VALUES
  ('Bến xe Miền Đông Mới', 'TP.HCM', '501 Hoàng Hữu Nam, TP. Thủ Đức', 'Bến xe lớn nhất khu vực phía Nam'),
  ('Bến xe Miền Tây', 'TP.HCM', '395 Kinh Dương Vương, Bình Tân', 'Cửa ngõ đi các tỉnh miền Tây'),
  ('Bến xe Đà Lạt', 'Lâm Đồng', '01 Tô Hiến Thành, TP. Đà Lạt', 'Bến xe trung tâm thành phố Đà Lạt'),
  ('Bến xe Mỹ Đình', 'Hà Nội', '20 Phạm Hùng, Nam Từ Liêm, Hà Nội', 'Bến xe trung tâm phía Tây Hà Nội');

INSERT INTO buses (bus_company_id, plate_number, seat_type, total_seats)
VALUES
  (1, '51B-12345', 'Giường nằm', 12),
  (2, '51B-67890', 'Limousine', 12),
  (3, '51B-54321', 'Ghế ngồi', 12);

INSERT INTO routes (from_city, to_city, origin_station_id, destination_station_id, distance_km, duration_minutes, base_price)
VALUES
  ('TP.HCM', 'Đà Lạt', 1, 3, 305, 420, 280000),
  ('TP.HCM', 'Cần Thơ', 2, 2, 170, 210, 165000),
  ('Hà Nội', 'Hải Phòng', 4, 4, 120, 120, 120000);

INSERT INTO trips (route_id, bus_id, bus_company_id, departure_date, departure_time, price, seat_type, available_seats)
VALUES
  (1, 1, 1, CURRENT_DATE + INTERVAL '1 day', '08:00:00', 280000, 'Giường nằm', 12),
  (1, 2, 2, CURRENT_DATE + INTERVAL '1 day', '22:00:00', 350000, 'Limousine', 12),
  (2, 3, 3, CURRENT_DATE + INTERVAL '1 day', '09:30:00', 165000, 'Ghế ngồi', 12);

INSERT INTO trip_seats (trip_id, seat_no, status)
SELECT t.id, s.seat_no, 'AVAILABLE'
FROM trips t
CROSS JOIN (VALUES ('A1'),('A2'),('A3'),('A4'),('B1'),('B2'),('B3'),('B4'),('C1'),('C2'),('C3'),('C4')) AS s(seat_no);

INSERT INTO posts (title, summary, content)
VALUES
  ('Ưu đãi đặt vé sớm dịp lễ', 'Giảm ngay 10% khi đặt vé trước 7 ngày trên hệ thống VivuToday.', 'Chương trình áp dụng cho tất cả tuyến đường liên tỉnh.'),
  ('Mở rộng tuyến TP.HCM - Đà Lạt', 'Tăng cường thêm 10 chuyến mỗi ngày phục vụ nhu cầu du lịch.', 'Hành khách có thể chọn ghế trực tiếp trên sơ đồ.');

