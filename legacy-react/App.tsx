import React, { useCallback, useEffect, useState } from 'react';
import { Tab } from './domain/types';
import { useCabin } from './hooks/useCabin';
import { useBookingForm } from './hooks/useBookingForm';
import { Footer, Header, MobileBar } from './components/Layout';
import { Home } from './pages/Home';
import { Gallery } from './pages/Gallery';
import { Book } from './pages/Book';
import { Admin } from './pages/Admin';

// Admin is not in the public nav; reach it at #admin. (Obscurity ≠ security — see Admin notice.)
const fromHash = (): Tab => (location.hash === '#admin' ? 'admin' : 'home');

/** Composition root only: wires state to pages. No business rules live here. */
export default function App() {
  const cabin = useCabin();
  const form = useBookingForm(cabin);
  const [tab, setTab] = useState<Tab>(fromHash);
  const go = useCallback((t: Tab) => { setTab(t); history.replaceState(null, '', t === 'admin' ? '#admin' : location.pathname); window.scrollTo({ top: 0 }); }, []);
  useEffect(() => { const on = () => setTab(fromHash()); window.addEventListener('hashchange', on); return () => window.removeEventListener('hashchange', on); }, []);

  return (
    <div className="overflow-x-clip min-h-screen" style={{ paddingTop: 'var(--safe-area-inset-top)' }}>
      <Header tab={tab} go={go} />
      {tab === 'home' && <Home settings={cabin.settings} go={go} />}
      {tab === 'gallery' && <Gallery go={go} />}
      {tab === 'book' && <Book settings={cabin.settings} form={form} go={go} />}
      {tab === 'admin' && <Admin cabin={cabin} />}
      <Footer />
      {tab !== 'book' && tab !== 'admin' && <MobileBar rate={cabin.settings.baseRate} go={go} />}
    </div>
  );
}
