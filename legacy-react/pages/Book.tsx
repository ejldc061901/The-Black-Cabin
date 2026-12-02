import React from 'react';
import { Calendar, Check, CreditCard, Lock, Smartphone, Users } from 'lucide-react';
import { CABIN, PAYMENT_METHODS, RULES } from '../config/cabin';
import { IMG } from '../config/images';
import { Settings, Tab } from '../domain/types';
import { BookingForm } from '../hooks/useBookingForm';
import { fmt } from '../domain/pricing';
import { prettyDate, today } from '../domain/dates';
import { Eyebrow, Field, Notice } from '../components/ui';

function Confirmation({ form, go }: { form: BookingForm; go: (t: Tab) => void }) {
  const b = form.confirmation!;
  return (
    <div className="card mt-7 p-6 sm:p-8 max-w-[760px]">
      <span className="w-14 h-14 rounded-full bg-[var(--green2)] grid place-items-center"><Check size={28} className="text-[var(--amber2)]" aria-hidden /></span>
      <h2 className="font-display text-[32px] mt-4">You&apos;re booked in.</h2>
      <p className="text-[var(--muted)] mt-1">Keep this reference handy when you message the host.</p>
      <div className="mt-5 bg-[var(--green)] border border-[var(--line)] rounded-2xl p-5 flex flex-wrap justify-between gap-4">
        <div><div className="eyebrow !text-[var(--muted)]">BOOKING REFERENCE</div><div className="font-display text-[32px] tracking-wide">{b.ref}</div></div>
        <div className="sm:text-right"><div className="eyebrow !text-[var(--muted)]">TOTAL</div><div className="font-extrabold text-[22px]">{fmt(b.total)}</div><div className="text-[13px] text-[var(--muted)]">{b.payment}</div></div>
      </div>
      <p className="mt-4 text-[14px]"><b>{b.name}</b> · {prettyDate(b.checkIn)} → {prettyDate(b.checkOut)} · {b.nights} night(s) · {b.guests} guest(s)</p>
      <div className="flex flex-wrap gap-3 mt-6"><button onClick={form.reset} className="btn-amber">Make another booking</button><button onClick={() => go('home')} className="btn-ghost">Back home</button></div>
      <p className="text-[12px] text-[var(--muted)] mt-4">Checkout is a preview: no payment is taken and no email is sent yet.</p>
    </div>
  );
}

export function Book({ settings, form, go }: { settings: Settings; form: BookingForm; go: (t: Tab) => void }) {
  const { f, set, price, availability: a } = form;
  return (
    <main className="max-w-[1240px] mx-auto px-4 sm:px-6 py-8">
      <Eyebrow>BOOK NOW</Eyebrow><h1 className="font-display text-[clamp(32px,5vw,52px)] leading-none mt-2">Reserve your stay</h1>
      <p className="text-[var(--muted)] mt-2">{CABIN.location} · Entire cabin · Hosted by {CABIN.host}</p>
      {form.confirmation ? <Confirmation form={form} go={go} /> : (
        <div className="grid lg:grid-cols-[1.15fr_0.85fr] gap-5 mt-7 items-start">
          <div className="space-y-5">
            <section className="card p-5 sm:p-6"><h2 className="font-display text-[22px] flex items-center gap-2"><Calendar size={20} className="text-[var(--amber)]" aria-hidden /> Dates &amp; guests</h2>
              <div className="grid sm:grid-cols-3 gap-4 mt-4">
                <Field label="Check-in" id="ci"><input id="ci" type="date" min={today()} value={f.checkIn} onChange={e => set('checkIn', e.target.value)} /></Field>
                <Field label="Check-out" id="co"><input id="co" type="date" min={f.checkIn || today()} value={f.checkOut} onChange={e => set('checkOut', e.target.value)} /></Field>
                <Field label={`Guests (max ${settings.maxGuests})`} id="gu"><select id="gu" value={f.guests} onChange={e => set('guests', Number(e.target.value))}>{Array.from({ length: settings.maxGuests }, (_, i) => i + 1).map(n => <option key={n} value={n}>{n} guest{n > 1 ? 's' : ''}</option>)}</select></Field>
              </div>
              <p aria-live="polite" className={`mt-4 text-[13px] font-bold ${a.ok ? 'text-emerald-300' : 'text-amber-300'}`}>{a.ok ? `✓ Available for ${price.nights} night(s)` : `${a.reason ?? ''} ${a.conflicts.slice(0, 4).join(', ')}`}</p>
            </section>
            <section className="card p-5 sm:p-6"><h2 className="font-display text-[22px] flex items-center gap-2"><Users size={20} className="text-[var(--amber)]" aria-hidden /> Guest details</h2>
              <div className="grid sm:grid-cols-2 gap-4 mt-4">
                <Field label="Full name" id="nm"><input id="nm" type="text" autoComplete="name" value={f.name} onChange={e => set('name', e.target.value)} /></Field>
                <Field label="Phone" id="ph"><input id="ph" type="tel" autoComplete="tel" placeholder="0917 000 0000" value={f.phone} onChange={e => set('phone', e.target.value)} /></Field>
                <Field label="Email" id="em" className="sm:col-span-2"><input id="em" type="email" autoComplete="email" value={f.email} onChange={e => set('email', e.target.value)} /></Field>
                <Field label="Notes for host (optional)" id="nt" className="sm:col-span-2"><input id="nt" type="text" placeholder="Arrival time, celebration…" value={f.notes} onChange={e => set('notes', e.target.value)} /></Field>
              </div></section>
            <section className="card p-5 sm:p-6"><h2 className="font-display text-[22px] flex items-center gap-2"><CreditCard size={20} className="text-[var(--amber)]" aria-hidden /> Payment method</h2>
              <div role="radiogroup" aria-label="Payment method" className="grid sm:grid-cols-2 gap-3 mt-4">{PAYMENT_METHODS.map(p => { const on = f.payment === p.id, Icon = p.id.startsWith('Card') ? CreditCard : Smartphone; return (
                <button key={p.id} role="radio" aria-checked={on} onClick={() => set('payment', p.id)} className={`text-left border rounded-2xl p-4 flex gap-3 ${on ? 'border-[var(--amber)] bg-[var(--amber)]/10' : 'border-[var(--line)]'}`}><Icon size={20} className="text-[var(--amber2)] shrink-0 mt-0.5" aria-hidden /><span><b className="block text-[15px]">{p.id}</b><span className="text-[13px] text-[var(--muted)]">{p.desc}</span></span>{on && <Check size={18} className="ml-auto text-[var(--amber)]" aria-hidden />}</button>); })}</div>
              <label className="check-row mt-5"><input type="checkbox" checked={f.agree} onChange={e => set('agree', e.target.checked)} /> <span>I agree to the house rules: {RULES(settings).slice(0, 2).join('; ')}; quiet hours after 10:00 PM.</span></label>
              {form.error && <div className="mt-4"><Notice tone="err">{form.error}</Notice></div>}
              <button onClick={form.submit} disabled={form.busy} className="btn-amber w-full mt-5 !py-3.5">{form.busy ? 'Saving your booking…' : `Reserve — ${fmt(price.total)}`}</button>
              <p className="text-center text-[12px] text-[var(--muted)] mt-3 flex items-center justify-center gap-1"><Lock size={12} aria-hidden /> Preview checkout · you won&apos;t be charged yet</p></section>
          </div>
          <aside className="card p-5 sm:p-6 lg:sticky lg:top-[96px]">
            <div className="eyebrow !text-[var(--muted)]">PRICE DETAILS</div>
            <div className="font-display text-[28px] mt-1">{fmt(settings.baseRate)} <span className="text-[14px] text-[var(--muted)] font-sans">/ night</span></div>
            <img src={IMG.hero} alt="" className="h-[150px] w-full object-cover rounded-2xl border border-[var(--line)] mt-4" />
            <dl className="space-y-3 text-[14px] mt-5">
              {[[`${fmt(settings.baseRate)} × ${price.nights} night(s)`, price.subtotal], ['Cleaning fee', price.cleaning], [`Service fee (${settings.serviceFeePct}%)`, price.service]].map(([k, v]) => <div key={k as string} className="flex justify-between"><dt className="text-[var(--muted)]">{k}</dt><dd className="font-bold">{fmt(v as number)}</dd></div>)}
              <div className="border-t border-[var(--line)] pt-3 flex justify-between text-[16px] font-extrabold"><dt>Total (PHP)</dt><dd>{fmt(price.total)}</dd></div>
            </dl>
          </aside>
        </div>)}
    </main>
  );
}
