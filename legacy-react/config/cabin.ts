import { UtensilsCrossed, Car, ShowerHead, Flame, Mountain, Trees } from 'lucide-react';
import { Settings } from '../domain/types';
import { IMG } from './images';
// Facts verified against the Airbnb listing (rooms/1304925422603900688).
export const CABIN = { name: 'The Black Cabin', by: 'by Arellanos', host: 'Mary Grace', location: 'Tanay, Philippines', rating: '5.0', reviews: 2, airbnb: 'https://www.airbnb.com/rooms/1304925422603900688', beds: '1 queen bed · 1 sofa bed' };
export const DEFAULT_SETTINGS: Settings = { baseRate: 4500, cleaningFee: 500, serviceFeePct: 10, blocked: [], checkInTime: '2:00 PM', checkOutTime: '11:00 AM', maxGuests: 3 };
export const GALLERY = [
  { src: IMG.hero, title: 'The Black A-Frame at Dusk', desc: 'Charcoal timber, warm light, and the forest closing in.', tag: 'EXTERIOR' },
  { src: IMG.interior, title: 'Bedroom + Small Kitchen', desc: 'A quiet sleeping nook beside a compact kitchen.', tag: 'INTERIOR' },
  { src: IMG.bbq, title: 'Outdoor Dining + BBQ Grill', desc: 'Long table, open air, grill ready.', tag: 'OUTDOORS' },
  { src: IMG.shower, title: 'Outdoor Shower', desc: 'A private rinse in the forest air.', tag: 'OUTDOORS' },
];
export const AMENITIES = [
  { icon: UtensilsCrossed, label: 'Kitchen', sub: 'Small kitchen for simple meals' },
  { icon: Car, label: 'Paid parking', sub: 'On the premises' },
  { icon: ShowerHead, label: 'Outdoor shower', sub: 'Private forest shower' },
  { icon: Flame, label: 'BBQ grill', sub: 'Outdoor dining + grill' },
  { icon: Mountain, label: 'Mountain air', sub: 'Fresh, cool, quiet' },
  { icon: Trees, label: 'Forest setting', sub: 'Surrounded by greenery' },
];
export const RULES = (s: Settings) => [`Check-in after ${s.checkInTime} · check-out by ${s.checkOutTime}`, `Maximum ${s.maxGuests} guests`, 'No smoking inside the cabin', 'Quiet hours after 10:00 PM', 'Leave the grill and outdoor area tidy', 'Message the host for late arrivals'];
export const PAYMENT_METHODS = [
  { id: 'GCash', desc: 'GCash wallet via PayMongo', group: 'PH' }, { id: 'Maya', desc: 'Maya wallet via PayMongo', group: 'PH' },
  { id: 'Card (PayMongo)', desc: 'Visa / Mastercard', group: 'PH' }, { id: 'Card (Stripe)', desc: 'International cards', group: 'INTL' },
];
