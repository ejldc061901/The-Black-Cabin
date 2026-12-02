import React from 'react';
import { Star } from 'lucide-react';
import { CABIN } from '../config/cabin';
export const Eyebrow = ({ children }: { children: React.ReactNode }) => <p className="eyebrow">{children}</p>;
export const SectionTitle = ({ eyebrow, title, aside }: { eyebrow: string; title: React.ReactNode; aside?: string }) => (
  <div className="flex flex-wrap items-end justify-between gap-3 mb-6"><div><Eyebrow>{eyebrow}</Eyebrow><h2 className="font-display text-[clamp(28px,4vw,44px)] leading-tight mt-2">{title}</h2></div>{aside && <p className="max-w-[420px] text-[var(--muted)] text-[15px] leading-relaxed">{aside}</p>}</div>
);
export const Rating = () => <span className="inline-flex items-center gap-1 font-bold"><Star size={14} className="fill-[var(--amber)] text-[var(--amber)]" aria-hidden />{CABIN.rating}<span className="font-medium text-[var(--muted)]"> · {CABIN.reviews} reviews</span></span>;
export const Notice = ({ tone, children }: { tone: 'ok' | 'err'; children: React.ReactNode }) => <p role={tone === 'err' ? 'alert' : 'status'} className={`text-[13px] rounded-xl px-4 py-3 border ${tone === 'ok' ? 'bg-emerald-500/10 border-emerald-500/30 text-emerald-200' : 'bg-red-500/10 border-red-500/30 text-red-200'}`}>{children}</p>;
export const Field = ({ label, id, children, className = '' }: { label: string; id: string; children: React.ReactNode; className?: string }) => <div className={className}><label htmlFor={id}>{label}</label><div className="mt-1.5">{children}</div></div>;
