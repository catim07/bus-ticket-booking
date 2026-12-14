import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export default async function AdminRoutesPage() {
  const routes = await api.getRoutes();

  return (
    <div>
      <h2 className="fw-bold mb-4">{VI.admin.routes}</h2>
      <div className="table-responsive bg-white p-3 rounded shadow-sm">
        <table className="table table-sm table-hover mb-0">
          <thead>
            <tr>
              <th>ID</th>
              <th>Điểm đi</th>
              <th>Điểm đến</th>
              <th>Nhà xe</th>
              <th>Giá</th>
            </tr>
          </thead>
          <tbody>
            {routes.map((r, i) => (
              <tr key={String(r.id ?? i)}>
                <td>{String(r.id)}</td>
                <td>{r.from}</td>
                <td>{r.to}</td>
                <td>{r.busCompany || '-'}</td>
                <td>{r.price ? `${Number(r.price).toLocaleString('vi-VN')} đ` : '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

