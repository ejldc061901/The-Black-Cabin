import { useMemo, useState } from 'react';
import { Booking } from '../domain/types';
import { Cabin } from './useCabin';
import { quote } from '../domain/pricing';
import { checkAvailability } from '../domain/availability';
import { bookingRef } from '../domain/reference';
import { toISO } from '../domain/dates';

const plusDays = (n: number) => { const d = new Date(); d.setDate(d.getDate() + n); return toISO(d); };
const EMAIL = /^\S+@\S+\.\S+$/;

/** Form state + validation. Availability and price are derived live, never stored. */
export function useBookingForm(cabin: Cabin) {
  const { settings, bookings, addBooking, errorText } = cabin;
  const [f, setF] = useState({ checkIn: plusDays(7), checkOut: plusDays(9), guests: 2, name: '', phone: '', email: '', notes: '', payment: 'GCash', agree: false });
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState('');
  const [confirmation, setConfirmation] = useState<Booking | null>(null);
  const set = <K extends keyof typeof f>(k: K, v: (typeof f)[K]) => setF(p => ({ ...p, [k]: v }));

  const price = useMemo(() => quote(settings, f.checkIn, f.checkOut), [settings, f.checkIn, f.checkOut]);
  const availability = useMemo(() => checkAvailability(settings, bookings, f.checkIn, f.checkOut, f.guests), [settings, bookings, f.checkIn, f.checkOut, f.guests]);

  function validate(): string {
    if (!f.name.trim() || !f.phone.trim() || !f.email.trim()) return 'Please complete your name, phone, and email.';
    if (!EMAIL.test(f.email)) return 'Please enter a valid email address.';
    if (!availability.ok) return availability.reason ?? 'These dates are not available.';
    return f.agree ? '' : 'Please accept the house rules to reserve.';
  }
  async function submit() {
    const problem = validate(); setError(problem); if (problem) return;
    setBusy(true);
    try {
      setConfirmation(await addBooking({ ref: bookingRef(), name: f.name.trim(), phone: f.phone.trim(), email: f.email.trim(), notes: f.notes.trim(), checkIn: f.checkIn, checkOut: f.checkOut, guests: f.guests, nights: price.nights, total: price.total, payment: f.payment, status: 'Confirmed' }));
    } catch (e) { setError(errorText(e)); } finally { setBusy(false); }
  }
  const reset = () => { setConfirmation(null); setF(p => ({ ...p, name: '', phone: '', email: '', notes: '', agree: false })); };
  return { f, set, price, availability, busy, error, confirmation, submit, reset };
}
export type BookingForm = ReturnType<typeof useBookingForm>;
