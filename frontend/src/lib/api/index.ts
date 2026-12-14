import type { BusCompany, PostItem, RouteItem, Station, TicketBooking } from './types';

const API_BASE =
  typeof window === 'undefined'
    ? process.env.INTERNAL_API_URL || process.env.NEXT_PUBLIC_API_URL || 'http://localhost:18080/api/v1'
    : process.env.NEXT_PUBLIC_API_URL || 'http://localhost:18080/api/v1';

async function fetchJson<T>(path: string, init?: RequestInit): Promise<T | null> {
  try {
    const res = await fetch(`${API_BASE}${path}`, {
      ...init,
      headers: {
        'Content-Type': 'application/json',
        ...(init?.headers || {}),
      },
    });
    if (!res.ok) return null;
    return (await res.json()) as T;
  } catch {
    return null;
  }
}

export const api = {
  async getBusCompanies(): Promise<BusCompany[]> {
    return (await fetchJson<BusCompany[]>('/catalog/bus-companies')) ?? [];
  },

  async getStations(): Promise<Station[]> {
    return (await fetchJson<Station[]>('/catalog/stations')) ?? [];
  },

  async getRoutes(filters?: {
    from?: string;
    to?: string;
    busCompany?: string;
    seatType?: string;
    maxPrice?: number;
  }): Promise<RouteItem[]> {
    const params = new URLSearchParams();
    if (filters?.from) params.set('from', filters.from);
    if (filters?.to) params.set('to', filters.to);
    if (filters?.seatType) params.set('seatType', filters.seatType);
    if (typeof filters?.maxPrice === 'number' && filters.maxPrice > 0) {
      params.set('maxPrice', String(filters.maxPrice));
    }
    const page = await fetchJson<{ content?: Array<{ id: number; price: number; seatType: string; busCompany?: { name?: string }; route?: { fromCity?: string; toCity?: string } }> }>(
      `/trips?${params.toString()}`
    );
    if (!page?.content) return [];
    let list: RouteItem[] = page.content.map((t) => ({
      id: t.id,
      from: t.route?.fromCity || '',
      to: t.route?.toCity || '',
      busCompany: t.busCompany?.name || '',
      seatType: t.seatType,
      price: t.price,
    }));
    if (filters?.busCompany) {
      const b = filters.busCompany.toLowerCase();
      list = list.filter((r) => String(r.busCompany || '').toLowerCase().includes(b));
    }
    return list;
  },

  async getPosts(): Promise<PostItem[]> {
    return (await fetchJson<PostItem[]>('/posts')) ?? [];
  },

  async getBookings(): Promise<TicketBooking[]> {
    return (await fetchJson<TicketBooking[]>('/admin/bookings')) ?? [];
  },

  async checkTicket(ticketCode: string, phoneOrEmail: string): Promise<TicketBooking | null> {
    const res = await fetchJson<{ booking?: TicketBooking }>('/tickets/check', {
      method: 'POST',
      body: JSON.stringify({ ticketCode, phoneOrEmail }),
    });
    return res?.booking ?? null;
  },
};
