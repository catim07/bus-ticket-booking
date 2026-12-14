'use client';

import { Suspense, useEffect, useMemo, useState } from 'react';
import { useSearchParams } from 'next/navigation';
import '@/styles/booking.css';
import { api } from '@/lib/api';
import type { RouteItem } from '@/lib/api/types';
import { VI } from '@/i18n/vi';

const ALL_SEATS = ['A1', 'A2', 'A3', 'A4', 'B1', 'B2', 'B3', 'B4', 'C1', 'C2', 'C3', 'C4'];

function BookingContent() {
  const searchParams = useSearchParams();
  const [from, setFrom] = useState(searchParams.get('from') || '');
  const [to, setTo] = useState(searchParams.get('to') || '');
  const [busCompany, setBusCompany] = useState(searchParams.get('busCompany') || '');
  const [maxPrice, setMaxPrice] = useState('');
  const [routes, setRoutes] = useState<RouteItem[]>([]);
  const [loading, setLoading] = useState(true);

  const [selectedTrip, setSelectedTrip] = useState<RouteItem | null>(null);
  const [selectedSeats, setSelectedSeats] = useState<string[]>([]);
  const [customerName, setCustomerName] = useState('');
  const [phone, setPhone] = useState('');
  const [bookingSuccess, setBookingSuccess] = useState<string | null>(null);

  useEffect(() => {
    let active = true;
    api
      .getRoutes({
        from: from || undefined,
        to: to || undefined,
        busCompany: busCompany || undefined,
        maxPrice: maxPrice ? Number(maxPrice) : undefined,
      })
      .then((data) => {
        if (active) setRoutes(data);
      })
      .finally(() => {
        if (active) setLoading(false);
      });
    return () => {
      active = false;
    };
  }, [from, to, busCompany, maxPrice]);

  const totalPrice = useMemo(() => {
    const unit = Number(selectedTrip?.price || 200000);
    return unit * selectedSeats.length;
  }, [selectedTrip, selectedSeats]);

  function toggleSeat(seat: string) {
    setSelectedSeats((prev) =>
      prev.includes(seat) ? prev.filter((s) => s !== seat) : [...prev, seat]
    );
  }

  function handleConfirm(e: React.FormEvent) {
    e.preventDefault();
    if (!selectedTrip || selectedSeats.length === 0) return;
    setBookingSuccess(
      `Đặt vé thành công (Pha 1 tạm): ${selectedTrip.from} → ${selectedTrip.to}, ghế ${selectedSeats.join(', ')}, tổng ${totalPrice.toLocaleString('vi-VN')} đ.`
    );
    setSelectedSeats([]);
  }

  return (
    <div className="container py-5 booking-page">
      <h1 className="fw-bold mb-4">{VI.booking.title}</h1>

      <div className="row g-2 mb-4 bg-light p-3 rounded">
        <div className="col-md-3">
          <input
            className="form-control"
            placeholder="Điểm đi"
            value={from}
            onChange={(e) => setFrom(e.target.value)}
          />
        </div>
        <div className="col-md-3">
          <input
            className="form-control"
            placeholder="Điểm đến"
            value={to}
            onChange={(e) => setTo(e.target.value)}
          />
        </div>
        <div className="col-md-3">
          <input
            className="form-control"
            placeholder="Nhà xe"
            value={busCompany}
            onChange={(e) => setBusCompany(e.target.value)}
          />
        </div>
        <div className="col-md-3">
          <input
            type="number"
            className="form-control"
            placeholder="Giá tối đa (VNĐ)"
            value={maxPrice}
            onChange={(e) => setMaxPrice(e.target.value)}
          />
        </div>
      </div>

      {loading ? (
        <p className="text-muted">{VI.common.loading}</p>
      ) : routes.length === 0 ? (
        <p className="text-muted">{VI.common.empty}</p>
      ) : (
        <div className="row g-3">
          <div className="col-lg-7">
            {routes.map((r, idx) => (
              <div className="card mb-3 shadow-sm" key={String(r.id ?? idx)}>
                <div className="card-body d-flex justify-content-between align-items-center">
                  <div>
                    <h5 className="fw-bold mb-1">{r.from} → {r.to}</h5>
                    <p className="text-muted small mb-0">
                      {r.busCompany || 'Nhà xe đối tác'} • {r.seatType || 'Giường nằm'}
                    </p>
                  </div>
                  <div className="text-end">
                    <div className="fw-bold text-primary mb-1">
                      {r.price ? `${Number(r.price).toLocaleString('vi-VN')} đ` : '200.000 đ'}
                    </div>
                    <button
                      type="button"
                      className="btn btn-sm btn-primary"
                      onClick={() => {
                        setSelectedTrip(r);
                        setSelectedSeats([]);
                        setBookingSuccess(null);
                      }}
                    >
                      {VI.booking.selectSeat}
                    </button>
                  </div>
                </div>
              </div>
            ))}
          </div>

          <div className="col-lg-5">
            {selectedTrip && (
              <div className="card shadow-sm p-3">
                <h5 className="fw-bold mb-2">
                  {selectedTrip.from} → {selectedTrip.to}
                </h5>
                <p className="small text-muted mb-3">{VI.booking.selectSeat}:</p>
                <div className="d-flex flex-wrap gap-2 mb-3">
                  {ALL_SEATS.map((seat) => {
                    const active = selectedSeats.includes(seat);
                    return (
                      <button
                        key={seat}
                        type="button"
                        onClick={() => toggleSeat(seat)}
                        className={`btn btn-sm ${active ? 'btn-success' : 'btn-outline-secondary'}`}
                        style={{ width: 54 }}
                      >
                        {seat}
                      </button>
                    );
                  })}
                </div>
                <p className="mb-1 small">
                  {VI.booking.selectedSeats}: <strong>{selectedSeats.join(', ') || 'Chưa chọn'}</strong>
                </p>
                <p className="mb-3 fw-bold text-primary">
                  {VI.booking.totalPrice}: {totalPrice.toLocaleString('vi-VN')} đ
                </p>

                <form onSubmit={handleConfirm}>
                  <div className="mb-2">
                    <input
                      className="form-control form-control-sm"
                      placeholder="Họ tên hành khách"
                      value={customerName}
                      onChange={(e) => setCustomerName(e.target.value)}
                      required
                    />
                  </div>
                  <div className="mb-3">
                    <input
                      className="form-control form-control-sm"
                      placeholder="Số điện thoại"
                      value={phone}
                      onChange={(e) => setPhone(e.target.value)}
                      required
                    />
                  </div>
                  <button
                    type="submit"
                    className="btn btn-warning w-100 fw-bold"
                    disabled={selectedSeats.length === 0}
                  >
                    {VI.booking.confirmBooking}
                  </button>
                </form>

                {bookingSuccess && (
                  <div className="alert alert-success mt-3 mb-0 small">{bookingSuccess}</div>
                )}
              </div>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

export default function BookingPage() {
  return (
    <Suspense fallback={<div className="container py-5">{VI.common.loading}</div>}>
      <BookingContent />
    </Suspense>
  );
}

