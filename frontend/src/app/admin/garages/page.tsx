import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export default async function AdminGaragesPage() {
  const companies = await api.getBusCompanies();

  return (
    <div>
      <h2 className="fw-bold mb-4">{VI.admin.garages}</h2>
      <div className="table-responsive bg-white p-3 rounded shadow-sm">
        <table className="table table-sm table-hover mb-0">
          <thead>
            <tr>
              <th>ID</th>
              <th>Tên nhà xe</th>
              <th>Địa chỉ</th>
              <th>Điện thoại</th>
            </tr>
          </thead>
          <tbody>
            {companies.map((c, i) => (
              <tr key={String(c.id ?? i)}>
                <td>{String(c.id)}</td>
                <td>{c.name}</td>
                <td>{c.address || '-'}</td>
                <td>{c.phone || '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

