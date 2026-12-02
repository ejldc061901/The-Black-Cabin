import React from 'react';
import { MapPin, Users, BedDouble, Bath, ShieldCheck, Check, ArrowRight, Trees, Flame, ShowerHead } from 'lucide-react';
import { AMENITIES, CABIN, RULES } from '../config/cabin';
import { IMG } from '../config/images';
import { Settings, Tab } from '../domain/types';
import { fmt } from '../domain/pricing';
import { Rating, SectionTitle } from '../components/ui';

const STATS = [{ icon: Users, l: '3 guests', s: 'Couples & small families' }, { icon: BedDouble, l: '1 bedroom', s: CABIN.beds }, { icon: Bath, l: '1 bath', s: 'Plus outdoor shower' }];
const HIGHLIGHTS = [
  { img: IMG.hero, icon: Trees, t: 'Forest setting', d: "Tucked into Tanay's forest, surrounded by greenery and fresh mountain air." },
  { img: IMG.bbq, icon: Flame, t: 'Outdoor dining with BBQ grill', d: 'A grill and outdoor dining area for cooking and eating surrounded by nature.' },
  { img: IMG.interior, icon: ShowerHead, t: 'Rustic touches', d: "A small kitchen and an outdoor shower round out the cabin's off-the-grid feel." },
];
export function Home({ settings, go }: { settings: Settings; go: (t: Tab) => void }) {
  return (
    <main>
      <section className="max-w-[1240px] mx-auto px-4 sm:px-6 pt-5 sm:pt-7">
        <div className="relative rounded-[26px] overflow-hidden border border-[var(--line)] min-h-[520px] sm:min-h-[600px] flex items-end">
          <img src={IMG.hero} alt="Black A-frame cabin in the forest at dusk" className="absolute inset-0 w-full h-full object-cover" />
          <div className="absolute inset-0 bg-gradient-to-t from-black/90 via-black/35 to-black/10" />
          <div className="relative p-5 sm:p-9 lg:p-12 max-w-[820px]">
            <span className="inline-flex items-center gap-1 bg-white/15 backdrop-blur border border-white/20 text-[11px] font-bold px-3 py-1.5 rounded-full mb-4"><MapPin size={12} aria-hidden /> TANAY</span>
            <h1 className="font-display text-[clamp(38px,6vw,72px)] leading-[0.98] font-medium">Uncover the hidden<br />gem of the East.</h1>
            <p className="mt-4 text-[15px] sm:text-lg text-white/85 leading-relaxed max-w-[640px]">Escape to our bespoke Black Cabin, nestled in the heart of Tanay&apos;s pristine forest. Perfect for couples and small families — find comfort and reset in nature&apos;s embrace.</p>
            <div className="mt-5 flex flex-wrap items-center gap-3"><button onClick={() => go('book')} className="btn-amber">Reserve your stay <ArrowRight size={16} aria-hidden /></button><button onClick={() => go('gallery')} className="btn-light">View gallery</button><Rating /></div>
          </div>
        </div>
        <div className="grid sm:grid-cols-3 gap-3 mt-4">{STATS.map(x => <div key={x.l} className="card p-4 sm:p-5 flex gap-3"><span className="w-10 h-10 shrink-0 rounded-full bg-[var(--green)] grid place-items-center text-[var(--amber2)]"><x.icon size={19} aria-hidden /></span><div><div className="font-extrabold">{x.l}</div><div className="text-[13px] text-[var(--muted)]">{x.s}</div></div></div>)}</div>
      </section>

      <section className="max-w-[1240px] mx-auto px-4 sm:px-6 py-10 sm:py-14">
        <SectionTitle eyebrow="WHY STAY HERE" title={<>Small cabin.<br />Big reset.</>} aside="Made for slow mornings, forest air, and evenings around the grill." />
        <div className="grid md:grid-cols-3 gap-4">{HIGHLIGHTS.map(c => (
          <article key={c.t} className="card overflow-hidden group"><div className="h-[210px] overflow-hidden"><img src={c.img} alt={c.t} loading="lazy" className="w-full h-full object-cover group-hover:scale-[1.04] transition duration-500" /></div>
            <div className="p-5"><c.icon size={20} className="text-[var(--amber)]" aria-hidden /><h3 className="font-display text-[22px] mt-3">{c.t}</h3><p className="text-[14px] text-[var(--muted)] leading-relaxed mt-2">{c.d}</p></div></article>))}</div>
      </section>

      <section className="border-y border-[var(--line)] bg-[#0E140F]">
        <div className="max-w-[1240px] mx-auto px-4 sm:px-6 py-10 sm:py-14 grid lg:grid-cols-2 gap-10">
          <div><Rating /><h2 className="font-display text-[clamp(28px,4vw,40px)] mt-2">What this place offers</h2>
            <div className="grid sm:grid-cols-2 gap-3 mt-6">{AMENITIES.map(a => <div key={a.label} className="flex gap-3 bg-[var(--surface)] border border-[var(--line)] rounded-2xl p-4"><a.icon size={20} className="text-[var(--amber2)] shrink-0 mt-0.5" aria-hidden /><div><div className="font-bold text-[15px]">{a.label}</div><div className="text-[13px] text-[var(--muted)]">{a.sub}</div></div></div>)}</div></div>
          <div className="card p-6 self-start"><h3 className="font-display text-[24px] flex items-center gap-2"><ShieldCheck className="text-[var(--amber)]" aria-hidden /> House rules</h3>
            <ul className="mt-4 space-y-3 text-[14px] text-[var(--cream2)]">{RULES(settings).map(r => <li key={r} className="flex gap-2"><Check size={17} className="text-[var(--amber)] shrink-0 mt-0.5" aria-hidden />{r}</li>)}</ul>
            <p className="text-[13px] text-[var(--muted)] mt-4">Hosted by {CABIN.host} · 2 years hosting. Exact address is shared after booking.</p></div>
        </div>
      </section>

      <section className="max-w-[1240px] mx-auto px-4 sm:px-6 py-12">
        <div className="rounded-[26px] bg-[var(--green)] border border-[var(--line)] p-6 sm:p-10 flex flex-col md:flex-row md:items-center justify-between gap-6">
          <div><Eyebrow2 /><h2 className="font-display text-[clamp(28px,4vw,44px)] leading-tight mt-2">Your forest reset<br />is one booking away.</h2><p className="text-[var(--cream2)] mt-2">From {fmt(settings.baseRate)} / night · Cleaning {fmt(settings.cleaningFee)} · {settings.serviceFeePct}% service fee.</p></div>
          <div className="flex flex-col sm:flex-row gap-3"><button onClick={() => go('book')} className="btn-amber">Reserve dates <ArrowRight size={16} aria-hidden /></button><a href={CABIN.airbnb} target="_blank" rel="noopener noreferrer" className="btn-light text-center">View on Airbnb</a></div>
        </div>
      </section>
    </main>
  );
}
const Eyebrow2 = () => <p className="eyebrow !text-[var(--amber2)]">READY WHEN YOU ARE</p>;
