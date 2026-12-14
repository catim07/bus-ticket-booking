import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export default async function AdminVehiclesPage() {
  const routes = await api.getRoutes();

  return (
    <div>
      <h2 className="fw-bold mb-4">{VI.admin.vehicles}</h2>
      <div className="table-responsive bg-white p-3 rounded shadow-sm">
        <table className="table table-sm table-hover mb-0">
          <thead>
            <tr>
              <th>STT</th>
              <th>Nhà xe</th>
              <th>Loại xe</th>
              <th>Tuyến khai thác</th>
            </tr>
          </thead>
          <tbody>
            {routes.map((r, i) => (
              <tr key={String(r.id ?? i)}>
                <td>{i + 1}</td>
                <td>{r.busCompany || '-'}</td>
                <td>{r.seatType || 'Giường nằm'}</td>
                <td>{r.from} → {r.to}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

