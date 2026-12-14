import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export default async function AdminStationsPage() {
  const stations = await api.getStations();

  return (
    <div>
      <h2 className="fw-bold mb-4">{VI.admin.stations}</h2>
      <div className="table-responsive bg-white p-3 rounded shadow-sm">
        <table className="table table-sm table-hover mb-0">
          <thead>
            <tr>
              <th>ID</th>
              <th>Tên bến xe</th>
              <th>Tỉnh/Thành</th>
              <th>Địa chỉ</th>
            </tr>
          </thead>
          <tbody>
            {stations.map((s, i) => (
              <tr key={String(s.id ?? i)}>
                <td>{String(s.id)}</td>
                <td>{s.name}</td>
                <td>{s.province || '-'}</td>
                <td>{s.address || '-'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

