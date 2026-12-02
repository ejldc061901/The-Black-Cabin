const CHARS = 'ABCDEFGHJKMNPQRSTUVWXYZ23456789';
export function bookingRef(): string {
  const buf = crypto.getRandomValues(new Uint32Array(6));
  return 'BC-' + Array.from(buf, n => CHARS[n % CHARS.length]).join('');
}
