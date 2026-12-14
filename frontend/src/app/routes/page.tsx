import type { Metadata } from 'next';
import Link from 'next/link';
import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export const metadata: Metadata = {
  title: `${VI.nav.routes} | ${VI.brand.name}`,
  description: 'Danh sách các tuyến xe khách đang khai thác',
};

export default async function RoutesPage() {
  const routes = await api.getRoutes();

  return (
    <div className="container py-5">
      <h1 className="fw-bold mb-4">{VI.nav.routes}</h1>
      {routes.length === 0 ? (
        <p className="text-muted">{VI.common.empty}</p>
      ) : (
        <div className="row g-3">
          {routes.map((r, idx) => (
            <div className="col-md-4" key={String(r.id ?? idx)}>
              <div className="card h-100 shadow-sm">
                <div className="card-body">
                  <h5 className="fw-bold">{r.from} → {r.to}</h5>
                  <p className="text-muted small mb-1">{r.busCompany || 'Nhà xe đối tác'}</p>
                  <p className="text-primary fw-bold mb-2">
                    {r.price ? `${Number(r.price).toLocaleString('vi-VN')} đ` : 'Liên hệ'}
                  </p>
                  <Link
                    href={`/booking?from=${encodeURIComponent(r.from || '')}&to=${encodeURIComponent(r.to || '')}`}
                    className="btn btn-sm btn-primary"
                  >
                    {VI.common.bookNow}
                  </Link>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

