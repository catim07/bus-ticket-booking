'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import '@/styles/admin-dashboard.css';
import { VI } from '@/i18n/vi';

export default function AdminLayout({ children }: { children: React.ReactNode }) {
  const pathname = usePathname();
  if (pathname === '/admin/login') {
    return <>{children}</>;
  }

  const links = [
    { href: '/admin/dashboard', label: VI.admin.dashboard },
    { href: '/admin/bookings', label: VI.admin.bookings },
    { href: '/admin/garages', label: VI.admin.garages },
    { href: '/admin/routes', label: VI.admin.routes },
    { href: '/admin/stations', label: VI.admin.stations },
    { href: '/admin/vehicles', label: VI.admin.vehicles },
  ];

  return (
    <div className="d-flex min-vh-100">
      <aside className="bg-dark text-white p-3" style={{ width: 240 }}>
        <h5 className="fw-bold mb-4">VivuToday Admin</h5>
        <ul className="nav flex-column gap-1">
          {links.map((l) => (
            <li className="nav-item" key={l.href}>
              <Link
                href={l.href}
                className={`nav-link text-white ${pathname === l.href ? 'bg-primary rounded' : ''}`}
              >
                {l.label}
              </Link>
            </li>
          ))}
          <li className="nav-item mt-3">
            <Link href="/" className="nav-link text-warning">
              ← {VI.nav.home}
            </Link>
          </li>
        </ul>
      </aside>
      <div className="flex-grow-1 p-4 bg-light">{children}</div>
    </div>
  );
}

