import React from 'react';
import { ExternalLink } from 'lucide-react';
import { CABIN } from '../config/cabin';
import { Tab } from '../domain/types';
import { fmt } from '../domain/pricing';
const NAV: { id: Tab; label: string }[] = [{ id: 'home', label: 'Home' }, { id: 'gallery', label: 'Gallery' }, { id: 'book', label: 'Book now' }];
type P = { tab: Tab; go: (t: Tab) => void };

export const Header = ({ tab, go }: P) => (
  <header className="sticky top-0 z-40 border-b border-[var(--line)] bg-[rgba(11,15,12,0.92)] backdrop-blur" style={{ paddingTop: 'var(--safe-area-inset-top)' }}>
    <div className="max-w-[1240px] mx-auto px-4 sm:px-6 py-3 flex items-center justify-between gap-3">
      <button onClick={() => go('home')} className="flex items-center gap-3 text-left" aria-label="Go to home">
        <span className="w-10 h-10 rounded-full bg-[var(--amber)] text-[#171106] grid place-items-center font-display font-bold text-lg">B</span>
        <span className="leading-tight"><span className="block font-display font-semibold text-[17px]">{CABIN.name} <span className="text-[var(--amber)]">{CABIN.by}</span></span><span className="block text-[11px] tracking-[0.14em] uppercase text-[var(--muted)]">{CABIN.location} • Entire cabin</span></span>
      </button>
      <nav aria-label="Main" className="flex items-center gap-1.5">
        {NAV.map(n => <button key={n.id} aria-current={tab === n.id ? 'page' : undefined} onClick={() => go(n.id)} className={`px-3.5 py-2 rounded-full text-[13px] font-bold border ${tab === n.id ? 'tab-active border-transparent' : 'border-transparent text-[var(--cream2)] hover:border-[var(--line)]'}`}>{n.label}</button>)}
      </nav>
    </div>
  </header>
);
export const Footer = () => (
  <footer className="border-t border-[var(--line)] bg-[#080C09] mt-4">
    <div className="max-w-[1240px] mx-auto px-4 sm:px-6 py-8 flex flex-wrap justify-between gap-4">
      <div><div className="font-display text-[22px]">{CABIN.name} <span className="text-[var(--amber)]">{CABIN.by}</span></div><p className="text-[13px] text-[var(--muted)] mt-2 max-w-[520px]">Entire cabin in {CABIN.location}. Hosted by {CABIN.host}. Sleeps 3 · 1 bedroom · {CABIN.beds} · 1 bath.</p></div>
      <a href={CABIN.airbnb} target="_blank" rel="noopener noreferrer" className="self-start inline-flex items-center gap-1.5 text-[13px] font-bold text-[var(--amber2)]">View on Airbnb <ExternalLink size={13} /></a>
    </div>
    <div className="border-t border-[var(--line)] py-4 text-center text-[12px] text-[var(--muted)]">© {new Date().getFullYear()} {CABIN.name} {CABIN.by}</div>
  </footer>
);
export const MobileBar = ({ rate, go }: { rate: number; go: (t: Tab) => void }) => (
  <div className="lg:hidden sticky bottom-0 z-30 bg-[rgba(11,15,12,0.95)] backdrop-blur border-t border-[var(--line)] px-4 py-3 flex items-center justify-between" style={{ paddingBottom: 'max(0.75rem, env(safe-area-inset-bottom))' }}>
    <span><b>{fmt(rate)}</b><span className="text-[13px] text-[var(--muted)]"> / night</span></span><button onClick={() => go('book')} className="btn-amber !py-2.5 !px-5 text-[13px]">Reserve</button>
  </div>
);
