import { api } from '@/lib/api';
import { VI } from '@/i18n/vi';

export default async function AdminBookingsPage() {
  const bookings = await api.getBookings();

  return (
    <div>
      <h2 className="fw-bold mb-4">{VI.admin.bookings}</h2>
      <div className="table-responsive bg-white p-3 rounded shadow-sm">
        <table className="table table-sm table-hover mb-0">
          <thead>
            <tr>
              <th>Mã vé</th>
              <th>Khách hàng</th>
              <th>SĐT</th>
              <th>Tuyến</th>
              <th>Trạng thái</th>
            </tr>
          </thead>
          <tbody>
            {bookings.map((b, i) => (
              <tr key={String(b.id ?? i)}>
                <td>{String(b.ticketCode || b.id)}</td>
                <td>{b.customerName || '-'}</td>
                <td>{b.phone || '-'}</td>
                <td>{b.route || '-'}</td>
                <td>{b.status || 'CONFIRMED'}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}

