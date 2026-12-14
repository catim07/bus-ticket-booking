import { describe, it, expect, vi, beforeEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import React from 'react';
import TicketCheckPage from '@/app/ticket-check/page';
import { api } from '@/lib/api';

vi.mock('@/lib/api', () => ({
  api: {
    checkTicket: vi.fn(),
    getRoutes: vi.fn(),
  },
}));

describe('TicketCheckPage', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('hiển thị thông báo khi không tìm thấy vé', async () => {
    (api.checkTicket as ReturnType<typeof vi.fn>).mockResolvedValue(null);
    render(React.createElement(TicketCheckPage));
    fireEvent.change(screen.getByPlaceholderText('VD: VVT-2025-001'), { target: { value: 'VVT-999' } });
    fireEvent.change(screen.getByPlaceholderText('0901234567 hoặc email@example.com'), { target: { value: '0901234567' } });
    fireEvent.click(screen.getByRole('button', { name: /Kiểm tra vé/i }));

    await waitFor(() => {
      expect(screen.getByText(/Không tìm thấy vé khớp/i)).toBeTruthy();
    });
  });

  it('hiển thị thông tin vé khi tìm thấy', async () => {
    (api.checkTicket as ReturnType<typeof vi.fn>).mockResolvedValue({
      id: 1,
      ticketCode: 'VVT-2025-001',
      customerName: 'Nguyễn Văn A',
      route: 'TP.HCM -> Đà Lạt',
      seats: ['A1'],
      status: 'CONFIRMED',
    });
    render(React.createElement(TicketCheckPage));
    fireEvent.change(screen.getByPlaceholderText('VD: VVT-2025-001'), { target: { value: 'VVT-2025-001' } });
    fireEvent.change(screen.getByPlaceholderText('0901234567 hoặc email@example.com'), { target: { value: '0901234567' } });
    fireEvent.click(screen.getByRole('button', { name: /Kiểm tra vé/i }));

    await waitFor(() => {
      expect(screen.getByText(/VVT-2025-001/i)).toBeTruthy();
      expect(screen.getByText(/Nguyễn Văn A/i)).toBeTruthy();
    });
  });
});

