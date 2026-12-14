import type { Metadata } from 'next';
import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export const metadata: Metadata = {
  title: `${VI.nav.stations} | ${VI.brand.name}`,
  description: 'Danh sách bến xe khách trên toàn quốc',
};

export default async function StationsPage() {
  const stations = await api.getStations();

  return (
    <div className="container py-5">
      <h1 className="fw-bold mb-4">{VI.nav.stations}</h1>
      {stations.length === 0 ? (
        <p className="text-muted">{VI.common.empty}</p>
      ) : (
        <div className="row g-3">
          {stations.map((s, idx) => (
            <div className="col-md-4" key={String(s.id ?? idx)}>
              <div className="card h-100 shadow-sm">
                <div className="card-body">
                  <h5 className="fw-bold">{s.name}</h5>
                  {s.province && <span className="badge bg-secondary mb-2">{s.province}</span>}
                  <p className="text-muted small mb-0">{s.address || s.description || ''}</p>
                </div>
              </div>
            </div>
          ))}
        </div>
      )}
    </div>
  );
}

