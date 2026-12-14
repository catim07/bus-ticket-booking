import Link from 'next/link';
import '@/styles/home.css';
import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export default async function HomePage() {
  const [routes, companies, posts] = await Promise.all([
    api.getRoutes(),
    api.getBusCompanies(),
    api.getPosts(),
  ]);

  return (
    <div className="home-page">
      <section className="hero-banner bg-primary text-white py-5">
        <div className="container">
          <h1 className="fw-bold mb-3">{VI.brand.name}</h1>
          <p className="lead mb-4">Tìm kiếm và đặt vé xe khách trực tuyến nhanh chóng, an toàn.</p>
          <form action="/booking" method="GET" className="row g-2 bg-white p-3 rounded shadow-sm text-dark">
            <div className="col-md-3">
              <input name="from" className="form-control" placeholder="Điểm đi (VD: Hà Nội)" />
            </div>
            <div className="col-md-3">
              <input name="to" className="form-control" placeholder="Điểm đến (VD: Sài Gòn)" />
            </div>
            <div className="col-md-3">
              <input name="date" type="date" className="form-control" />
            </div>
            <div className="col-md-3 d-grid">
              <button type="submit" className="btn btn-warning fw-bold">
                <i className="fa-solid fa-magnifying-glass me-1" /> {VI.common.search}
              </button>
            </div>
          </form>
        </div>
      </section>

      <section className="container py-5">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h3 className="fw-bold mb-0">Tuyến đường phổ biến</h3>
          <Link href="/routes" className="text-decoration-none">Xem tất cả</Link>
        </div>
        <div className="row g-3">
          {routes.slice(0, 6).map((r, idx) => (
            <div className="col-md-4" key={String(r.id ?? idx)}>
              <div className="card h-100 shadow-sm">
                <div className="card-body">
                  <h5 className="card-title fw-bold">{r.from} → {r.to}</h5>
                  <p className="card-text text-muted small mb-1">{r.busCompany || 'Nhà xe đối tác'}</p>
                  <p className="card-text fw-bold text-primary mb-2">
                    {r.price ? `${Number(r.price).toLocaleString('vi-VN')} đ` : 'Liên hệ'}
                  </p>
                  <Link href={`/booking?from=${encodeURIComponent(r.from || '')}&to=${encodeURIComponent(r.to || '')}`} className="btn btn-sm btn-outline-primary">
                    {VI.common.bookNow}
                  </Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      </section>

      <section className="bg-light py-5">
        <div className="container">
          <div className="d-flex justify-content-between align-items-center mb-3">
            <h3 className="fw-bold mb-0">Nhà xe nổi bật</h3>
            <Link href="/bus-companies" className="text-decoration-none">Xem tất cả</Link>
          </div>
          <div className="row g-3">
            {companies.slice(0, 4).map((c, idx) => (
              <div className="col-md-3" key={String(c.id ?? idx)}>
                <div className="card h-100 shadow-sm">
                  <div className="card-body">
                    <h6 className="fw-bold">{c.name}</h6>
                    <p className="text-muted small mb-0">{c.address || c.description || 'Dịch vụ vận tải hành khách'}</p>
                  </div>
                </div>
              </div>
            ))}
          </div>
        </div>
      </section>

      <section className="container py-5">
        <div className="d-flex justify-content-between align-items-center mb-3">
          <h3 className="fw-bold mb-0">Tin tức &amp; Khuyến mãi</h3>
          <Link href="/posts" className="text-decoration-none">Xem tất cả</Link>
        </div>
        <div className="row g-3">
          {posts.slice(0, 3).map((p, idx) => (
            <div className="col-md-4" key={String(p.id ?? idx)}>
              <div className="card h-100 shadow-sm">
                <div className="card-body">
                  <h6 className="fw-bold">{p.title}</h6>
                  <p className="text-muted small mb-0">{p.summary || ''}</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
