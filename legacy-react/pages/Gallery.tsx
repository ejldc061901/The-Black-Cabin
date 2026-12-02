import React, { useEffect, useState } from 'react';
import { ChevronLeft, ChevronRight, X } from 'lucide-react';
import { GALLERY } from '../config/cabin';
import { Tab } from '../domain/types';
import { Eyebrow } from '../components/ui';

export function Gallery({ go }: { go: (t: Tab) => void }) {
  const [open, setOpen] = useState<number | null>(null);
  const n = GALLERY.length;
  useEffect(() => {
    if (open === null) return;
    const onKey = (e: KeyboardEvent) => { if (e.key === 'Escape') setOpen(null); if (e.key === 'ArrowRight') setOpen(i => ((i ?? 0) + 1) % n); if (e.key === 'ArrowLeft') setOpen(i => ((i ?? 0) + n - 1) % n); };
    window.addEventListener('keydown', onKey); return () => window.removeEventListener('keydown', onKey);
  }, [open, n]);
  const g = open !== null ? GALLERY[open] : null;
  return (
    <main className="max-w-[1240px] mx-auto px-4 sm:px-6 py-8">
      <Eyebrow>GALLERY</Eyebrow><h1 className="font-display text-[clamp(32px,5vw,54px)] leading-none mt-2">Four views,<br />one quiet cabin.</h1>
      <div className="grid sm:grid-cols-2 gap-4 mt-7">{GALLERY.map((x, i) => (
        <button key={x.title} onClick={() => setOpen(i)} className="text-left card overflow-hidden group relative"><img src={x.src} alt={x.title} loading="lazy" className="w-full h-[280px] sm:h-[340px] object-cover group-hover:scale-[1.03] transition duration-500" />
          <span className="absolute top-4 left-4 bg-black/60 backdrop-blur px-3 py-1.5 rounded-full text-[11px] font-extrabold tracking-widest">{x.tag}</span>
          <span className="block p-5"><span className="block font-display text-[22px]">{x.title}</span><span className="block text-[14px] text-[var(--muted)] mt-1">{x.desc}</span></span></button>))}</div>
      <button onClick={() => go('book')} className="btn-amber mt-6">Book this cabin</button>
      {g && (
        <div role="dialog" aria-modal="true" aria-label={g.title} className="fixed inset-0 z-50 overflow-y-auto bg-black/90 py-6 px-4" onClick={() => setOpen(null)}>
          <div className="min-h-full flex items-center justify-center"><div className="max-w-[920px] w-full" onClick={e => e.stopPropagation()}>
            <div className="flex justify-between items-center mb-3"><b>{g.title}</b><button aria-label="Close" autoFocus onClick={() => setOpen(null)} className="w-10 h-10 rounded-full bg-white/10 grid place-items-center"><X /></button></div>
            <img src={g.src} alt={g.title} className="w-full max-h-[70dvh] object-contain rounded-2xl" /><p className="text-white/70 text-sm mt-3">{g.desc}</p>
            <div className="flex justify-between mt-4"><button onClick={() => setOpen((open! + n - 1) % n)} className="btn-light flex items-center gap-1"><ChevronLeft size={16} /> Prev</button><button onClick={() => setOpen((open! + 1) % n)} className="btn-light flex items-center gap-1">Next <ChevronRight size={16} /></button></div>
          </div></div>
        </div>)}
    </main>
  );
}
