import type { Metadata } from 'next';
import Link from 'next/link';
import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export const metadata: Metadata = {
  title: `${VI.nav.busCompanies} | ${VI.brand.name}`,
  description: 'Danh sách nhà xe đối tác trên hệ thống',
};

export default async function BusCompaniesPage() {
  const companies = await api.getBusCompanies();

  return (
    <div className="container py-5">
      <h1 className="fw-bold mb-4">{VI.nav.busCompanies}</h1>
      {companies.length === 0 ? (
        <p className="text-muted">{VI.common.empty}</p>
      ) : (
        <div className="row g-3">
          {companies.map((c, idx) => (
            <div className="col-md-4" key={String(c.id ?? idx)}>
              <div className="card h-100 shadow-sm">
                <div className="card-body">
                  <h5 className="fw-bold">{c.name}</h5>
                  {c.address && <p className="text-muted small mb-1"><i className="fa-solid fa-location-dot me-1" />{c.address}</p>}
                  {c.phone && <p className="text-muted small mb-2"><i className="fa-solid fa-phone me-1" />{c.phone}</p>}
                  <Link href={`/booking?busCompany=${encodeURIComponent(c.name)}`} className="btn btn-sm btn-primary">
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

