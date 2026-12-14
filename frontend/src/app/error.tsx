'use client';

import { VI } from '@/i18n/vi';

export default function ErrorPage({
  error,
  reset,
}: {
  error: Error & { digest?: string };
  reset: () => void;
}) {
  return (
    <div className="container py-5 text-center">
      <h4 className="text-danger">{VI.common.error}</h4>
      <p className="text-muted small">{error.message}</p>
      <button className="btn btn-primary mt-2" onClick={reset}>
        {VI.common.retry}
      </button>
    </div>
  );
}

