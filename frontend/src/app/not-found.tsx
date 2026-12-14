import Link from 'next/link';
import { VI } from '@/i18n/vi';

export default function NotFound() {
  return (
    <div className="container py-5 text-center">
      <h2 className="fw-bold">404</h2>
      <p className="text-muted">{VI.common.empty}</p>
      <Link href="/" className="btn btn-primary">
        {VI.nav.home}
      </Link>
    </div>
  );
}

