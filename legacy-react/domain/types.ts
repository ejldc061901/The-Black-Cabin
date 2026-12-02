export type Booking = { id?: string; ref: string; name: string; phone: string; email: string; notes?: string; checkIn: string; checkOut: string; guests: number; nights: number; total: number; payment: string; status: 'Confirmed' | 'Cancelled'; sample?: boolean };
export type Settings = { baseRate: number; cleaningFee: number; serviceFeePct: number; blocked: string[]; checkInTime: string; checkOutTime: string; maxGuests: number };
export type Quote = { nights: number; subtotal: number; cleaning: number; service: number; total: number };
export type Tab = 'home' | 'gallery' | 'book' | 'admin';
