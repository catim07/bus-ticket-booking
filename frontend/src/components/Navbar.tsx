'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useState } from 'react';
import { VI } from '@/i18n/vi';

export function Navbar() {
  const pathname = usePathname();
  const [menuOpen, setMenuOpen] = useState(false);

  if (pathname?.startsWith('/admin')) {
    return null;
  }

  return (
    <header className="site-header">
      <div className="top-bar">
        <div className="container d-flex justify-content-between align-items-center py-1">
          <span>
            <i className="fa-solid fa-bus me-1" /> {VI.brand.name}
          </span>
          <span>
            <i className="fa-solid fa-phone me-1" /> Hotline: {VI.brand.hotline}
          </span>
        </div>
      </div>

      <nav className="navbar navbar-expand-lg navbar-light bg-white shadow-sm">
        <div className="container">
          <Link href="/" className="navbar-brand d-flex align-items-center">
            <img
              src="/assets/images/logo.png"
              alt={VI.brand.name}
              className="logo"
              style={{ height: 42, width: 'auto' }}
              onError={(e) => {
                (e.currentTarget as HTMLImageElement).style.display = 'none';
              }}
            />
            <span className="fw-bold ms-2 text-primary">VivuToday</span>
          </Link>

          <button
            className="navbar-toggler"
            type="button"
            aria-label="Toggle navigation"
            onClick={() => setMenuOpen((prev) => !prev)}
          >
            <span className="navbar-toggler-icon" />
          </button>

          <div className={`collapse navbar-collapse ${menuOpen ? 'show' : ''}`}>
            <ul className="navbar-nav ms-auto mb-2 mb-lg-0 gap-lg-2">
              <li className="nav-item">
                <Link className={`nav-link ${pathname === '/' ? 'active fw-bold text-primary' : ''}`} href="/">
                  {VI.nav.home}
                </Link>
              </li>
              <li className="nav-item">
                <Link className={`nav-link ${pathname === '/about' ? 'active fw-bold text-primary' : ''}`} href="/about">
                  {VI.nav.about}
                </Link>
              </li>
              <li className="nav-item">
                <Link className={`nav-link ${pathname === '/bus-companies' ? 'active fw-bold text-primary' : ''}`} href="/bus-companies">
                  {VI.nav.busCompanies}
                </Link>
              </li>
              <li className="nav-item">
                <Link className={`nav-link ${pathname === '/stations' ? 'active fw-bold text-primary' : ''}`} href="/stations">
                  {VI.nav.stations}
                </Link>
              </li>
              <li className="nav-item">
                <Link className={`nav-link ${pathname === '/routes' ? 'active fw-bold text-primary' : ''}`} href="/routes">
                  {VI.nav.routes}
                </Link>
              </li>
              <li className="nav-item">
                <Link className={`nav-link ${pathname === '/ticket-check' ? 'active fw-bold text-primary' : ''}`} href="/ticket-check">
                  {VI.nav.ticketCheck}
                </Link>
              </li>
              <li className="nav-item">
                <Link className={`nav-link ${pathname === '/posts' ? 'active fw-bold text-primary' : ''}`} href="/posts">
                  {VI.nav.posts}
                </Link>
              </li>
              <li className="nav-item">
                <Link className="nav-link" href="/admin/login">
                  {VI.nav.admin}
                </Link>
              </li>
            </ul>
          </div>
        </div>
      </nav>
    </header>
  );
}

