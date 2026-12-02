// Pure date helpers. All dates are local 'YYYY-MM-DD' strings (no UTC drift).
export const toISO = (d: Date) => `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
export const parse = (s: string) => new Date(`${s}T00:00:00`);
export const today = () => toISO(new Date());
export const nightsBetween = (a: string, b: string) => (a && b ? Math.round((parse(b).getTime() - parse(a).getTime()) / 86400000) : 0);
export function datesInRange(a: string, b: string): string[] {
  const out: string[] = [];
  for (const c = parse(a), end = parse(b); c < end; c.setDate(c.getDate() + 1)) out.push(toISO(c));
  return out;
}
export const prettyDate = (s: string) => parse(s).toLocaleDateString('en-PH', { month: 'short', day: 'numeric', year: 'numeric' });
