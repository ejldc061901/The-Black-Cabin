import { Quote, Settings } from './types';
import { nightsBetween } from './dates';
export const fmt = (n: number) => '₱' + n.toLocaleString('en-PH');
/** Single source of truth for price maths — UI and (later) server must agree. */
export function quote(s: Settings, checkIn: string, checkOut: string): Quote {
  const nights = Math.max(0, nightsBetween(checkIn, checkOut));
  const subtotal = s.baseRate * nights;
  const service = Math.round((subtotal * s.serviceFeePct) / 100);
  const cleaning = nights > 0 ? s.cleaningFee : 0;
  return { nights, subtotal, cleaning, service, total: subtotal + cleaning + service };
}
