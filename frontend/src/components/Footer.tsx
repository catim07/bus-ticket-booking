'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { VI } from '@/i18n/vi';

export function Footer() {
  const pathname = usePathname();
  if (pathname?.startsWith('/admin')) {
    return null;
  }

  return (
    <footer className="site-footer bg-light border-top mt-5 py-4">
      <div className="container">
        <div className="row gy-3">
          <div className="col-md-4">
            <h6 className="fw-bold">{VI.brand.name}</h6>
            <p className="text-muted small mb-1">Hotline: {VI.brand.hotline}</p>
            <p className="text-muted small mb-0">Email: {VI.brand.email}</p>
          </div>
          <div className="col-md-4">
            <h6 className="fw-bold">Liên kết nhanh</h6>
            <ul className="list-unstyled small mb-0">
              <li><Link href="/routes" className="text-decoration-none text-muted">{VI.nav.routes}</Link></li>
              <li><Link href="/bus-companies" className="text-decoration-none text-muted">{VI.nav.busCompanies}</Link></li>
              <li><Link href="/stations" className="text-decoration-none text-muted">{VI.nav.stations}</Link></li>
              <li><Link href="/ticket-check" className="text-decoration-none text-muted">{VI.nav.ticketCheck}</Link></li>
            </ul>
          </div>
          <div className="col-md-4">
            <h6 className="fw-bold">Hỗ trợ</h6>
            <ul className="list-unstyled small mb-0">
              <li><Link href="/about" className="text-decoration-none text-muted">{VI.nav.about}</Link></li>
              <li><Link href="/posts" className="text-decoration-none text-muted">{VI.nav.posts}</Link></li>
              <li><Link href="/booking" className="text-decoration-none text-muted">{VI.common.bookNow}</Link></li>
            </ul>
          </div>
        </div>
        <hr className="my-3" />
        <p className="text-center text-muted small mb-0">
          © 2025-2026 {VI.brand.name}. All rights reserved.
        </p>
      </div>
    </footer>
  );
}

