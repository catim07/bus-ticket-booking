import { VI } from '@/i18n/vi';

export default function Loading() {
  return (
    <div className="container py-5 text-center">
      <div className="spinner-border text-primary" role="status" />
      <p className="mt-2 text-muted">{VI.common.loading}</p>
    </div>
  );
}

