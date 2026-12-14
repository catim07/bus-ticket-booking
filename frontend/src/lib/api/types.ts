export interface BusCompany {
  id: number | string;
  name: string;
  image?: string;
  description?: string;
  address?: string;
  phone?: string;
  rating?: number;
  routes?: string[];
  [key: string]: unknown;
}

export interface Station {
  id: number | string;
  name: string;
  province?: string;
  address?: string;
  image?: string;
  description?: string;
  [key: string]: unknown;
}

export interface RouteItem {
  id: number | string;
  from: string;
  to: string;
  distance?: string;
  duration?: string;
  price?: number;
  image?: string;
  busCompany?: string;
  departureTime?: string;
  seatType?: string;
  availableSeats?: number;
  [key: string]: unknown;
}

export interface TicketBooking {
  id: number | string;
  ticketCode?: string;
  customerName?: string;
  phone?: string;
  email?: string;
  route?: string;
  busCompany?: string;
  departureDate?: string;
  departureTime?: string;
  seats?: string[];
  totalPrice?: number;
  status?: string;
  [key: string]: unknown;
}

export interface PostItem {
  id: number | string;
  title: string;
  summary?: string;
  content?: string;
  image?: string;
  createdAt?: string;
  [key: string]: unknown;
}

