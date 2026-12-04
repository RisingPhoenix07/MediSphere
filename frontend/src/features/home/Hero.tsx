import type { FormEvent } from 'react';
import { HeroHeading, HeroSearch } from '../../motion/HeroMotion';
import Icon from '../../components/Icon';
import MedicineSearchInput from '../directory/MedicineSearchInput';
import Link from '../../router/Link';
export default function Hero({ query, onQueryChange, onSearch, onPrescription }: { query: string; onQueryChange: (value: string) => void; onSearch: (value: string) => void; onPrescription: () => void }) {
  function search(e: FormEvent<HTMLFormElement>) { e.preventDefault(); if (query.trim()) onSearch(query.trim()); }
  return <section className="hero" aria-labelledby="hero-title">
    <div className="container">
      <div className="hero-copy">
        <p className="eyebrow">Your local healthcare partner <span /></p>
        <HeroHeading id="hero-title" immediate>Find Medicines, Nearby Pharmacies &amp; Ambulance Services — <span>All in One Place</span></HeroHeading>
        <p className="hero-description">Search medicines, compare prices, locate nearby pharmacies, or find ambulance services when you need them.</p>
        <HeroSearch className="search-form" role="search" onSubmit={search}>
          <Icon name="search" size={25}/><label htmlFor="medicine-search" className="sr-only">Search for a medicine</label>
          <MedicineSearchInput id="medicine-search" placeholder="Search for a medicine (e.g. Paracetamol 500mg)" value={query} onValueChange={onQueryChange} required maxLength={100}/>
          <button className="button primary" type="submit">Search</button>
        </HeroSearch>
        <div className="quick-actions">
          <button type="button" onClick={onPrescription}><Icon name="camera" size={22}/> Upload Prescription</button>
          <Link to={{ page: 'pharmacies' }}><Icon name="pin" size={22}/> Nearby Pharmacies</Link>
          <Link to={{ page: 'ambulance' }}><Icon name="ambulance" size={23}/> Find Ambulance</Link>
        </div>
      </div>
    </div>
  </section>;
}
