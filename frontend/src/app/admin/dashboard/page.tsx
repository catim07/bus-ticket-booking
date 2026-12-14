import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export default async function AdminDashboardPage() {
  const [bookings, companies, routes, stations] = await Promise.all([
    api.getBookings(),
    api.getBusCompanies(),
    api.getRoutes(),
    api.getStations(),
  ]);

  const cards = [
    { label: VI.admin.bookings, value: bookings.length },
    { label: VI.admin.garages, value: companies.length },
    { label: VI.admin.routes, value: routes.length },
    { label: VI.admin.stations, value: stations.length },
  ];

  return (
    <div>
      <h2 className="fw-bold mb-4">{VI.admin.dashboard}</h2>
      <div className="row g-3">
        {cards.map((c) => (
          <div className="col-md-3" key={c.label}>
            <div className="card shadow-sm p-3">
              <div className="text-muted small">{c.label}</div>
              <div className="fs-3 fw-bold text-primary">{c.value}</div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}

