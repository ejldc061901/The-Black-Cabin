import { Booking, Settings } from './types';
import { datesInRange, nightsBetween, today } from './dates';
export type Availability = { ok: boolean; reason?: string; conflicts: string[] };
/** Pure rule: blocked dates AND existing confirmed bookings both block a stay. */
export function checkAvailability(s: Settings, bookings: Booking[], checkIn: string, checkOut: string, guests: number): Availability {
  if (!checkIn || !checkOut) return { ok: false, reason: 'Choose your dates.', conflicts: [] };
  if (checkIn < today()) return { ok: false, reason: 'Check-in cannot be in the past.', conflicts: [] };
  if (nightsBetween(checkIn, checkOut) <= 0) return { ok: false, reason: 'Check-out must be after check-in.', conflicts: [] };
  if (guests > s.maxGuests) return { ok: false, reason: `Maximum ${s.maxGuests} guests.`, conflicts: [] };
  const taken = new Set<string>(s.blocked);
  bookings.filter(b => b.status === 'Confirmed').forEach(b => datesInRange(b.checkIn, b.checkOut).forEach(d => taken.add(d)));
  const conflicts = datesInRange(checkIn, checkOut).filter(d => taken.has(d));
  return { ok: conflicts.length === 0, reason: conflicts.length ? 'Some nights are already taken.' : undefined, conflicts };
}
