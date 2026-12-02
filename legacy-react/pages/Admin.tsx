import React, { useState } from 'react';
import { Plus, Trash2, X } from 'lucide-react';
import { Cabin } from '../hooks/useCabin';
import { Booking, Settings } from '../domain/types';
import { fmt } from '../domain/pricing';
import { prettyDate, today } from '../domain/dates';
import { Eyebrow, Field, Notice } from '../components/ui';

const Stat = ({ l, v, s }: { l: string; v: string; s: string }) => <div className="card p-5"><div className="eyebrow !text-[var(--muted)]">{l.toUpperCase()}</div><div className="font-display text-[28px] mt-1">{v}</div><div className="text-[12px] text-[var(--muted)]">{s}</div></div>;
const BookingRow = ({ b, onRemove }: { b: Booking; onRemove: (id: string) => void }) => (
  <li className="border border-[var(--line)] rounded-2xl p-4 flex flex-wrap gap-3 justify-between">
    <div><b>{b.name}</b> <span className="text-[11px] bg-[var(--amber)] text-black font-extrabold px-2 py-0.5 rounded-full">{b.ref}</span>
      <div className="text-[13px] text-[var(--muted)] mt-1">{prettyDate(b.checkIn)} → {prettyDate(b.checkOut)} · {b.nights}n · {b.guests} guest(s) · {b.payment}</div><div className="text-[13px] text-[var(--muted)]">{b.email} · {b.phone}</div>{b.notes && <div className="text-[13px] mt-1">“{b.notes}”</div>}</div>
    <div className="text-right"><div className="font-extrabold">{fmt(b.total)}</div><div className="text-[12px] text-emerald-300 font-bold">{b.status}</div>{b.id && <button onClick={() => onRemove(b.id!)} className="text-[12px] text-red-300 underline mt-1 inline-flex items-center gap-1"><Trash2 size={12} aria-hidden /> Remove</button>}</div>
  </li>
);

export function Admin({ cabin }: { cabin: Cabin }) {
  const { settings, bookings, loading, saveSettings, removeBooking, errorText } = cabin;
  const [msg, setMsg] = useState<{ tone: 'ok' | 'err'; text: string } | null>(null);
  const [busy, setBusy] = useState(false);
  const [draft, setDraft] = useState<Settings>(settings);
  const [newBlock, setNewBlock] = useState('');
  const run = async (fn: () => Promise<void>, ok: string) => { setBusy(true); try { await fn(); setMsg({ tone: 'ok', text: ok }); } catch (e) { setMsg({ tone: 'err', text: errorText(e) }); } finally { setBusy(false); } };
  const save = (next: Settings, ok = 'Saved.') => run(async () => { await saveSettings(next); setDraft(next); }, ok);
  const live = bookings.filter(b => b.status === 'Confirmed');
  const num = (k: keyof Settings) => (e: React.ChangeEvent<HTMLInputElement>) => setDraft({ ...draft, [k]: Number(e.target.value) });
  return (
    <main className="max-w-[1240px] mx-auto px-4 sm:px-6 py-8">
      <Eyebrow>ADMIN</Eyebrow><h1 className="font-display text-[clamp(32px,5vw,52px)] leading-none mt-2">Manage the cabin</h1>
      <p className="text-[13px] text-amber-300 mt-3">Front-end preview: real access control (Spring Security) must be enforced on the server before launch.</p>
      {loading && <p className="text-[13px] text-[var(--muted)] mt-3">Loading…</p>}
      {msg && <div className="mt-4"><Notice tone={msg.tone}>{msg.text}</Notice></div>}
      <div className="grid grid-cols-2 lg:grid-cols-4 gap-3 mt-6">
        <Stat l="Bookings" v={String(live.length)} s="Confirmed" /><Stat l="Revenue" v={fmt(live.reduce((s, b) => s + b.total, 0))} s="Confirmed bookings" />
        <Stat l="Upcoming" v={String(live.filter(b => b.checkIn >= today()).length)} s="Future check-ins" /><Stat l="Base rate" v={fmt(settings.baseRate)} s="Per night" />
      </div>
      <div className="grid lg:grid-cols-[1.2fr_0.8fr] gap-5 mt-5 items-start">
        <section className="card p-5 sm:p-6"><h2 className="font-display text-[22px]">Bookings</h2>
          {bookings.length === 0 ? <p className="text-[14px] text-[var(--muted)] mt-3">No bookings yet.</p> : <ul className="mt-4 space-y-3">{bookings.map(b => <BookingRow key={b.id ?? b.ref} b={b} onRemove={id => run(() => removeBooking(id), 'Booking removed.')} />)}</ul>}</section>
        <div className="space-y-5">
          <section className="card p-5 sm:p-6"><h2 className="font-display text-[22px]">Pricing</h2>
            <div className="grid grid-cols-3 gap-3 mt-4"><Field label="Rate" id="r"><input id="r" type="number" min={0} value={draft.baseRate} onChange={num('baseRate')} /></Field><Field label="Cleaning" id="c"><input id="c" type="number" min={0} value={draft.cleaningFee} onChange={num('cleaningFee')} /></Field><Field label="Service %" id="s"><input id="s" type="number" min={0} max={50} value={draft.serviceFeePct} onChange={num('serviceFeePct')} /></Field></div>
            <button disabled={busy} onClick={() => save(draft, 'Pricing saved.')} className="btn-amber w-full mt-4">Save pricing</button></section>
          <section className="card p-5 sm:p-6"><h2 className="font-display text-[22px]">Blocked dates</h2>
            <div className="flex flex-wrap gap-2 mt-4">{settings.blocked.length === 0 && <span className="text-[13px] text-[var(--muted)]">None</span>}{settings.blocked.map(d => <span key={d} className="inline-flex items-center gap-2 bg-[var(--green)] border border-[var(--line)] rounded-full px-3 py-1.5 text-[13px] font-bold">{prettyDate(d)}<button aria-label={`Unblock ${d}`} onClick={() => save({ ...settings, blocked: settings.blocked.filter(x => x !== d) }, 'Date unblocked.')}><X size={14} /></button></span>)}</div>
            <div className="flex gap-2 mt-4"><input type="date" aria-label="Date to block" min={today()} value={newBlock} onChange={e => setNewBlock(e.target.value)} /><button disabled={!newBlock || settings.blocked.includes(newBlock)} onClick={() => { save({ ...settings, blocked: [...settings.blocked, newBlock].sort() }, 'Date blocked.'); setNewBlock(''); }} className="btn-amber shrink-0 !px-4"><Plus size={16} aria-hidden /> Block</button></div></section>
          <section className="card p-5 sm:p-6"><h2 className="font-display text-[22px]">Times &amp; capacity</h2>
            <div className="grid grid-cols-3 gap-3 mt-4"><Field label="Check-in" id="t1"><input id="t1" type="text" value={draft.checkInTime} onChange={e => setDraft({ ...draft, checkInTime: e.target.value })} /></Field><Field label="Check-out" id="t2"><input id="t2" type="text" value={draft.checkOutTime} onChange={e => setDraft({ ...draft, checkOutTime: e.target.value })} /></Field><Field label="Max guests" id="mg"><input id="mg" type="number" min={1} max={10} value={draft.maxGuests} onChange={num('maxGuests')} /></Field></div>
            <button disabled={busy} onClick={() => save(draft, 'Settings saved.')} className="btn-ghost w-full mt-4">Save settings</button></section>
        </div>
      </div>
    </main>
  );
}
