'use client';

import { useState } from 'react';
import '@/styles/ticket-check.css';
import { api } from '@/lib/api';
import type { TicketBooking } from '@/lib/api/types';
import { VI } from '@/i18n/vi';

export default function TicketCheckPage() {
  const [ticketCode, setTicketCode] = useState('');
  const [phoneOrEmail, setPhoneOrEmail] = useState('');
  const [result, setResult] = useState<TicketBooking | null>(null);
  const [searched, setSearched] = useState(false);
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e: React.FormEvent) {
    e.preventDefault();
    setLoading(true);
    setSearched(false);
    try {
      const found = await api.checkTicket(ticketCode, phoneOrEmail);
      setResult(found);
    } finally {
      setLoading(false);
      setSearched(true);
    }
  }

  return (
    <div className="container py-5 ticket-check-page">
      <div className="row justify-content-center">
        <div className="col-md-6">
          <div className="card shadow-sm p-4">
            <h2 className="fw-bold mb-3">{VI.ticketCheck.title}</h2>
            <form onSubmit={handleSubmit}>
              <div className="mb-3">
                <label className="form-label">{VI.ticketCheck.codeLabel}</label>
                <input
                  className="form-control"
                  value={ticketCode}
                  onChange={(e) => setTicketCode(e.target.value)}
                  required
                  placeholder="VD: VVT-2025-001"
                />
              </div>
              <div className="mb-3">
                <label className="form-label">{VI.ticketCheck.phoneOrEmailLabel}</label>
                <input
                  className="form-control"
                  value={phoneOrEmail}
                  onChange={(e) => setPhoneOrEmail(e.target.value)}
                  required
                  placeholder="0901234567 hoặc email@example.com"
                />
              </div>
              <button type="submit" className="btn btn-primary w-100" disabled={loading}>
                {loading ? VI.common.loading : VI.ticketCheck.submit}
              </button>
            </form>

            {searched && !result && (
              <div className="alert alert-warning mt-3 mb-0">{VI.ticketCheck.notFound}</div>
            )}

            {result && (
              <div className="alert alert-success mt-3 mb-0">
                <h6 className="fw-bold mb-1">Mã vé: {String(result.ticketCode || result.id)}</h6>
                <p className="mb-1 small">Khách hàng: {result.customerName || '-'}</p>
                <p className="mb-1 small">Tuyến: {result.route || '-'}</p>
                <p className="mb-1 small">Ghế: {Array.isArray(result.seats) ? result.seats.join(', ') : '-'}</p>
                <p className="mb-0 small">Trạng thái: {result.status || 'CONFIRMED'}</p>
              </div>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}

