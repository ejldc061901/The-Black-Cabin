import { useCallback, useEffect, useState } from 'react';
import { Booking, Settings } from '../domain/types';
import { DEFAULT_SETTINGS } from '../config/cabin';
import { BookingRepository, SettingsRepository, recordBookings, recordSettings } from '../services/repository';
const msg = (e: unknown) => (e instanceof Error ? e.message : 'Something went wrong');

/** Owns server state only. Repositories are injected, so tests can pass fakes. */
export function useCabin(bookingsRepo: BookingRepository = recordBookings, settingsRepo: SettingsRepository = recordSettings) {
  const [settings, setSettings] = useState<Settings>(DEFAULT_SETTINGS);
  const [settingsId, setSettingsId] = useState<string | null>(null);
  const [bookings, setBookings] = useState<Booking[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      try {
        const [b, s] = await Promise.all([bookingsRepo.list(), settingsRepo.load()]);
        setBookings(b); setSettingsId(s.id); setSettings({ ...DEFAULT_SETTINGS, ...s.value });
      } catch { /* backend unavailable (preview) — fall back to defaults */ } finally { setLoading(false); }
    })();
  }, [bookingsRepo, settingsRepo]);

  const saveSettings = useCallback(async (next: Settings) => {
    setSettingsId(await settingsRepo.save(settingsId, next)); setSettings(next);
  }, [settingsRepo, settingsId]);
  const addBooking = useCallback(async (b: Booking) => { const saved = await bookingsRepo.create(b); setBookings(p => [saved, ...p]); return saved; }, [bookingsRepo]);
  const removeBooking = useCallback(async (id: string) => { await bookingsRepo.remove(id); setBookings(p => p.filter(b => b.id !== id)); }, [bookingsRepo]);
  return { settings, bookings, loading, saveSettings, addBooking, removeBooking, errorText: msg };
}
export type Cabin = ReturnType<typeof useCabin>;
