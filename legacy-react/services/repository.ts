import { Booking, Settings } from '../domain/types';
/** Abstractions the UI depends on (DIP). Swap for Spring Boot REST without touching components. */
export interface BookingRepository { list(): Promise<Booking[]>; create(b: Booking): Promise<Booking>; remove(id: string): Promise<void> }
export interface SettingsRepository { load(): Promise<{ id: string | null; value: Partial<Settings> }>; save(id: string | null, v: Settings): Promise<string> }

async function call(action: string, args: unknown) {
  const res = await fetch('actions', { method: 'POST', headers: { 'content-type': 'application/json' }, body: JSON.stringify({ action, args }) });
  const json = await res.json().catch(() => ({}));
  if (!res.ok || json.error) throw new Error(json.error || 'Request failed');
  return json.data;
}
const toBooking = (r: any): Booking => ({ ...(r.value || {}), id: r.id });

export const recordBookings: BookingRepository = {
  async list() { return ((await call('records.list', { collection: 'bookings' })).records || []).map(toBooking); },
  async create(b) { return toBooking(await call('records.create', { collection: 'bookings', value: b, idempotency_key: 'booking-' + b.ref })); },
  async remove(id) { await call('records.delete', { collection: 'bookings', id }); },
};
export const recordSettings: SettingsRepository = {
  async load() { const r = (await call('records.list', { collection: 'cabin_settings' })).records || []; return r[0] ? { id: r[0].id, value: r[0].value } : { id: null, value: {} }; },
  async save(id, v) {
    if (id) { await call('records.replace', { collection: 'cabin_settings', id, value: v }); return id; }
    return (await call('records.create', { collection: 'cabin_settings', value: v, idempotency_key: 'cabin-settings-v1' })).id;
  },
};
