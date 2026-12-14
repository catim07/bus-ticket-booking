import type { Metadata } from 'next';
import '@/styles/about.css';
import { VI } from '@/i18n/vi';

export const metadata: Metadata = {
  title: `${VI.nav.about} | ${VI.brand.name}`,
  description: 'Giới thiệu hệ thống đặt vé xe khách trực tuyến VivuToday',
};

export default function AboutPage() {
  return (
    <div className="container py-5 about-page">
      <h1 className="fw-bold mb-3">{VI.nav.about}</h1>
      <p className="lead text-muted">
        VivuToday là nền tảng kết nối hành khách với các nhà xe uy tín trên toàn quốc, hỗ trợ tìm kiếm tuyến đường, chọn ghế trực quan và tra cứu vé dễ dàng.
      </p>
      <div className="row g-4 mt-3">
        <div className="col-md-4">
          <div className="card h-100 p-3 shadow-sm">
            <h5 className="fw-bold">Đặt vé nhanh chóng</h5>
            <p className="text-muted small mb-0">Tìm chuyến theo điểm đi, điểm đến, ngày khởi hành và giữ chỗ tức thì.</p>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card h-100 p-3 shadow-sm">
            <h5 className="fw-bold">Minh bạch giá vé</h5>
            <p className="text-muted small mb-0">Hiển thị rõ giá vé, loại ghế, giờ xuất bến và thông tin nhà xe.</p>
          </div>
        </div>
        <div className="col-md-4">
          <div className="card h-100 p-3 shadow-sm">
            <h5 className="fw-bold">Hỗ trợ 24/7</h5>
            <p className="text-muted small mb-0">Hotline {VI.brand.hotline} sẵn sàng hỗ trợ tra cứu và xử lý sự cố.</p>
          </div>
        </div>
      </div>
    </div>
  );
}

