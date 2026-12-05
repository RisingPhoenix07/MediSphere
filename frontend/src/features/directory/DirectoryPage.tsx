import { AnimatePresence } from 'motion/react';
import * as m from 'motion/react-m';
import { HeroArtwork, HeroHeading, HeroSearch } from '../../motion/HeroMotion';
import { useContext, useLayoutEffect, useState } from 'react';
import { MotionSettings } from '../../motion/MotionProvider';
import { accentEntrance, buttonPress, directoryHeroItem, directoryHeroSequence, directorySearchReveal, listingStagger, serviceEntrance, servicePanel, tween } from '../../motion/tokens';
import AnimatedStatNumber from './AnimatedStatNumber';
import Icon from '../../components/Icon';
import type { IconName } from '../../components/Icon';
import Modal from '../../components/Modal';
import MedicineSearchInput from './MedicineSearchInput';
import { DirectoryPreferences } from './DirectoryPreferences';
import DirectoryFilters, { SortSelect } from './DirectoryFilters';
import DirectoryMap from './DirectoryMap';
import ListingCard from './ListingCard';
import PharmacyDetails from './PharmacyDetails';
import { listings, medicinesForPharmacy, taka } from './directory.data';
import type { Listing, Pharmacy, Ambulance } from './directory.data';
import { filters, priceLimits, sorts } from './directory.filters';
import type { SelectedFilters } from './directory.filters';
import type { DirectoryKind } from './directory.types';
import { normalizeMedicineText } from './public-medicines';
import pharmacyHero from '../../assets/directory/pharmacy-hero.webp';
import ambulanceHero from '../../assets/directory/ambulance-hero.webp';

const heroImages = { pharmacy: pharmacyHero, ambulance: ambulanceHero };

const pageContent = {
  medicine: {
    label: 'Find Medicines', heading: 'Search & Buy Medicines Nearby',
    description: (city: string) => `Find genuine medicines, compare prices, check availability, and order from nearby pharmacies in ${city}.`,
    placeholder: 'Search by medicine name, brand, or generic name', results: 'Medicine Results', noun: 'medicines', pageSize: 9,
  },
  pharmacy: {
    label: 'Pharmacies', heading: 'Find Trusted Pharmacies Near You',
    description: (city: string) => `Explore sample pharmacy listings in ${city} by area, listed services, and medicines in the demo catalog.`,
    placeholder: 'Search by pharmacy, area, or medicine', results: 'Nearby Pharmacies', noun: 'pharmacies', pageSize: 6,
  },
  ambulance: {
    label: 'Ambulance', heading: 'Request Emergency Ambulance Support',
    description: (city: string) => `Find nearby ambulance services and compare estimated arrival times and fares from providers in ${city}.`,
    placeholder: 'Enter your area, hospital, or emergency pickup point', results: 'Available Ambulance Services', noun: 'ambulance providers', pageSize: 6,
  },
};

const ambulanceBenefits: { icon: IconName; title: string; text: string }[] = [
  { icon: 'clock', title: '24/7 Support', text: 'Emergency assistance anytime' },
  { icon: 'pin', title: 'Nearest Units', text: 'Find the closest ambulances' },
  { icon: 'bolt', title: 'Fast Response', text: 'Compare estimated arrival times' },
];

function matchesQuery(item: Listing, query: string) {
  let text = item.name;
  if (item.kind === 'medicine') text += ` ${item.generic} ${item.strength} ${item.category} ${item.provider}`;
  if (item.kind === 'pharmacy') {
    const stock = medicinesForPharmacy(item.name).flatMap(medicine => medicine.stock !== 'Out of Stock' ? [medicine.name, medicine.generic] : []);
    text += ` ${item.address} ${item.services.join(' ')} ${stock.join(' ')}`;
  }
  if (item.kind === 'ambulance') text += ` ${item.provider} ${item.area} Dhaka ${item.services.join(' ')}`;
  const haystack = normalizeMedicineText(text);
  return normalizeMedicineText(query).split(/\s+/).every(word => haystack.includes(word));
}

type Stat = { icon: IconName; title: string; text: string; value?: string; count?: number; detailCount?: number; price?: number };
function statsFor(kind: DirectoryKind, items: Listing[], city: string): Stat[] {
  if (kind === 'medicine') {
    const inStock = items.filter(item => item.kind === 'medicine' && item.stock !== 'Out of Stock');
    const prices = inStock.flatMap(item => item.kind === 'medicine' ? [item.price] : []);
    return [
      { icon: 'pill', title: 'Medicines Found', count: items.length, text: `For your search in ${city}` },
      { icon: 'store', title: 'Pharmacies Available', count: new Set(inStock.map(item => 'provider' in item ? item.provider : '')).size, text: 'With matching medicines in stock' },
      { icon: 'tag', title: 'Best Price Found', price: prices.length ? Math.min(...prices) : undefined, text: prices.length ? 'Lowest in-stock price' : 'No matching prices' },
    ];
  }
  if (kind === 'pharmacy') {
    const open = items.filter(item => item.kind === 'pharmacy' && item.open).length;
    const delivery = items.filter(item => item.kind === 'pharmacy' && item.freeDelivery).length;
    return [
      { icon: 'store', title: 'Pharmacies Found', count: items.length, text: `In and around ${city}` },
      { icon: 'clock', title: 'Open Now', count: open, text: 'Pharmacies with sample opening hours' },
      { icon: 'truck', title: 'Free Delivery', detailCount: delivery, text: 'sample locations' },
    ];
  }
  const arrival = items.filter(item => item.kind === 'ambulance' && item.available && item.arrival <= 15).length;
  const prices = items.flatMap(item => item.kind === 'ambulance' ? [item.price] : []);
  return [
    { icon: 'ambulance', title: `${items.length} Ambulances Nearby`, text: `Across ${city} and surrounding areas` },
    { icon: 'clock', title: `${arrival} Available Within 15 min`, text: 'Based on sample arrival times' },
    { icon: 'coins', title: 'Lowest Starting Fare', value: prices.length ? taka(Math.min(...prices)) : undefined, text: prices.length ? '' : 'No matching fares' },
  ];
}

function ListingDetails({ item, request, onClose }: { item: Listing; request: boolean; onClose: () => void }) {
  const { reduced } = useContext(MotionSettings);
  const shared = item.kind === 'ambulance' && !request;
  return <Modal titleLayoutId={shared ? `${item.id}-detail-title` : undefined} immediate={item.kind === 'ambulance' && request} title={item.name} onClose={onClose}>
    <p className="demo-note">{request ? 'This is a sample listing. Ambulance booking and dispatch are unavailable here.' : 'Sample listing for the MediSphere prototype.'}</p>
    {item.kind === 'medicine' && <>
      <p>{item.generic} · {item.strength} · {item.category}</p>
      <p>{item.provider} · {item.distance} km</p>
      <p><strong>{taka(item.price, 2)}</strong> · {item.stock} · {item.prescription ? 'Prescription required' : 'No prescription required'}</p>
    </>}
    {item.kind === 'pharmacy' && <PharmacyDetails item={item}/>}
    {item.kind === 'ambulance' && <>
      {item.image && !request && <m.div className="ambulance-detail-image" layoutId={shared ? `${item.id}-detail-photo` : undefined}>
        <img src={item.image} alt="" width={288} height={208}/>
      </m.div>}
      <m.div {...(shared && !reduced ? servicePanel : {})}><p>{item.provider} · {item.area}, Dhaka</p>
      <p>{item.arrival} min sample arrival estimate · {taka(item.price)} sample fare</p>
      <p>{item.features.join(' · ')}</p></m.div>
    </>}
    <div className="modal-footer"><button type="button" className="button secondary" onClick={onClose}>Close</button></div>
  </Modal>;
}

export default function DirectoryPage({ kind, city, area, routeQuery, availability, distance, onSearch, onAvailability, onDistance, onClearRouteFilters }: {
  kind: DirectoryKind; city: string; area?: string; routeQuery?: string; availability?: string; distance?: string;
  onSearch?: (query: string) => void;
  onAvailability: (values: string[]) => string[];
  onDistance?: (values: string[]) => void;
  onClearRouteFilters: (resetSearch: boolean) => void;
}) {
  const content = pageContent[kind];
  const { reduced } = useContext(MotionSettings);
  const directoryMotion = kind !== 'ambulance' && !reduced;
  const defaultPrice = kind === 'pharmacy' ? [0, 0] as const : priceLimits[kind];
  const preferences = useContext(DirectoryPreferences);
  const saved = preferences?.[kind];
  const [localSearch, setLocalSearch] = useState(kind === 'pharmacy' ? saved?.localSearch ?? '' : '');
  const query = routeQuery ?? localSearch;
  const [draft, setDraft] = useState(query);
  const [previousQuery, setPreviousQuery] = useState(query);
  if (previousQuery !== query) {
    setPreviousQuery(query);
    setDraft(query);
  }
  const [localFilters, setLocalFilters] = useState<SelectedFilters>(saved?.filters ?? {});
  const selected: SelectedFilters = {
    ...localFilters,
    Availability: [...(localFilters.Availability ?? []), ...(availability ? [availability] : [])],
    Distance: distance ? [distance] : [],
  };
  const [price, setPrice] = useState<readonly [number, number]>(saved?.price ?? defaultPrice);
  const [sort, setSort] = useState(saved?.sort ?? '');
  const [page, setPage] = useState(1);
  const [listView, setListView] = useState(saved?.listView ?? false);
  useLayoutEffect(() => {
    if (preferences) preferences[kind] = { localSearch: kind === 'pharmacy' ? localSearch : '', filters: localFilters, price, sort, listView };
  }, [preferences, kind, localSearch, localFilters, price, sort, listView]);
  const [detail, setDetail] = useState<{ item: Listing; request: boolean } | null>(null);
  const [cart, setCart] = useState<string[]>([]);
  const [cartOpen, setCartOpen] = useState(false);
  const [mappedListing, setMappedListing] = useState<Pharmacy | Ambulance | null>(null);
  const searchScope = JSON.stringify([city, area, query, availability, distance]);
  const [previousScope, setPreviousScope] = useState(searchScope);
  if (previousScope !== searchScope) {
    setPreviousScope(searchScope);
    setPage(1);
    setMappedListing(null);
    setDetail(null);
  }
  const items = city === 'Dhaka' ? listings[kind].filter(item => {
    if (area && item.kind === 'pharmacy' && !item.address.toLowerCase().includes(area.toLowerCase())) return false;
    if (area && item.kind === 'ambulance' && !item.area.toLowerCase().includes(area.toLowerCase())) return false;
    return matchesQuery(item, query);
  }) : [];
  const filtered = items.filter(item =>
    (!('price' in item) || (item.price >= price[0] && item.price <= price[1])) &&
    filters[kind].every(group => {
      const values = selected[group.label];
      return !values?.length || group.choices.some(choice => values.includes(choice.label) && choice.matches(item));
    }));
  const compare = sorts[kind].find(option => option.label === sort)?.compare;
  if (compare) filtered.sort(compare);
  const pageCount = Math.ceil(filtered.length / content.pageSize);
  const activePage = Math.min(page, Math.max(pageCount, 1));
  const start = (activePage - 1) * content.pageSize;
  const currentResults = filtered.slice(start, start + content.pageSize);

  const selectedListing = currentResults.some(item => item.id === mappedListing?.id) ? mappedListing : null;

  const cards = currentResults.map((item, index) => <ListingCard key={item.id} item={item} entranceIndex={index} inCart={cart.includes(item.id)}
    selected={selectedListing?.id === item.id}
    onDetails={() => {
      if (item.kind !== 'medicine') setMappedListing(item);
      setDetail({ item, request: false });
    }} onPrimary={() => primaryAction(item)}/>);

  function clearFilters(resetSearch = false) {
    if (resetSearch) {
      setDraft('');
      setLocalSearch('');
    }
    onClearRouteFilters(resetSearch);
    setLocalFilters({});
    setPrice(defaultPrice);
    setSort('');
    setPage(1);
  }

  function sortResults(value: string) {
    setSort(value);
    setPage(1);
  }

  function primaryAction(item: Listing) {
    if (item.kind === 'medicine') {
      if (cart.includes(item.id)) setCartOpen(true);
      else setCart(previous => previous.includes(item.id) ? previous : [...previous, item.id]);
    } else if (item.kind === 'pharmacy') {
      setMappedListing(item);
      const map = document.getElementById('directory-map');
      map?.focus({ preventScroll: true });
      map?.scrollIntoView({ block: 'nearest' });
    } else {
      setMappedListing(item);
      setDetail({ item, request: true });
    }
  }

  return <div className={`directory-page directory-${kind}`}>
    <section className="directory-hero" aria-labelledby="directory-title">
      {kind !== 'medicine' && <HeroArtwork className="directory-hero-image" image={heroImages[kind]} standalone={kind === 'ambulance'}/>}
      <div className="directory-hero-inner">
        <m.div className="directory-hero-copy" variants={directoryMotion ? directoryHeroSequence : undefined}
          initial={directoryMotion ? 'hidden' : false} animate={directoryMotion ? 'visible' : undefined}>
          <m.p className="eyebrow" variants={directoryMotion ? directoryHeroItem : undefined}>{content.label}<span/></m.p>
          <HeroHeading id="directory-title" immediate={kind === "ambulance"} {...(kind === "ambulance" && !reduced ? serviceEntrance : {})} variants={directoryMotion ? directoryHeroItem : undefined}>{content.heading}</HeroHeading>
          <m.p className="directory-description" {...(kind === "ambulance" && !reduced ? serviceEntrance : {})} variants={directoryMotion ? directoryHeroItem : undefined}>{content.description(city)}</m.p>
          <HeroSearch immediate={kind === "ambulance"} className="directory-search search-form" role="search"
            variants={kind === 'pharmacy' && directoryMotion ? directorySearchReveal : undefined} onSubmit={event => {
            event.preventDefault();
            const term = draft.trim();
            if (onSearch) onSearch(term);
            else setLocalSearch(term);
            setPage(1);
            setMappedListing(null);
          }}>
            <Icon name="search" size={22}/>
            <label className="sr-only" htmlFor="directory-search">Search {content.noun}</label>
            {kind === 'medicine' ? <MedicineSearchInput id="directory-search" placeholder={content.placeholder}
              value={draft} onValueChange={setDraft} maxLength={100}/> :
              <input id="directory-search" type="search" placeholder={content.placeholder}
                value={draft} onChange={event => setDraft(event.target.value)} maxLength={100}/>}
            <m.button type="submit" className="button primary" whileTap={!reduced ? buttonPress : undefined}>{kind === 'ambulance' ? 'Find Ambulance' : 'Search'}</m.button>
          </HeroSearch>
          {kind === 'ambulance' && <ul className="ambulance-benefits">
            {ambulanceBenefits.map((benefit, index) => <li key={benefit.title}>
              <m.span className="directory-accent-icon" {...(!reduced ? accentEntrance : {})}
                transition={{ ...tween('standard'), delay: index * listingStagger }}>
                <Icon name={benefit.icon} size={22}/>
              </m.span>
              <span><strong>{benefit.title}</strong><small>{benefit.text}</small></span>
            </li>)}
          </ul>}
        </m.div>
      </div>
    </section>
    <div className="directory-layout">
      <DirectoryFilters kind={kind} items={items} selected={selected} price={price} sort={sort}
        onFilter={(label, values) => {
          if (label === 'Distance') onDistance?.(values);
          else {
            const next = label === 'Availability' ? onAvailability(values) : values;
            setLocalFilters(previous => ({ ...previous, [label]: next }));
          }
          setPage(1);
        }}
        onPrice={next => { setPrice(next); setPage(1); }} onSort={sortResults} onClear={() => clearFilters()}/>
      <div className="directory-content">
        <div className="directory-stats">
          {statsFor(kind, filtered, city).map((stat, index) => <m.div className="directory-stat" key={stat.icon}
            initial={directoryMotion ? { opacity: 0, y: 8 } : false} animate={{ opacity: 1, y: 0 }}
            transition={{ ...tween('standard'), delay: directoryMotion ? index * .04 : 0 }}>
            {kind === 'ambulance' ? <m.span className="directory-accent-icon" {...(!reduced ? accentEntrance : {})}
              transition={{ ...tween('standard'), delay: index * listingStagger }}><Icon name={stat.icon} size={30}/></m.span> :
              <Icon name={stat.icon} size={30}/>}
            <div>
              <strong>{stat.count !== undefined && <><AnimatedStatNumber value={stat.count} reduced={reduced}/> </>}{stat.title}</strong>
              <div className="stat-detail">
                {stat.price !== undefined ? <b><AnimatedStatNumber value={stat.price} reduced={reduced} currency/></b> : stat.value && <b>{stat.value}</b>}
                {stat.text && <span>
                  {stat.detailCount !== undefined && <>Available at <AnimatedStatNumber value={stat.detailCount} reduced={reduced}/> </>}
                  {stat.text}
                </span>}
              </div>
            </div>
          </m.div>)}
        </div>
        <div className={kind === 'medicine' || city !== 'Dhaka' ? 'results-layout' : 'results-layout with-map'}>
          <section className="directory-results" aria-labelledby="directory-results-title">
            <div className="results-heading">
              <div>
                <h2 id="directory-results-title">{content.results}</h2>
                <p aria-live="polite">{filtered.length > 0 ? `Showing ${start + 1}–${start + currentResults.length} of ${filtered.length} sample ${content.noun}` : `0 sample ${content.noun}`}</p>
              </div>
              <div className="results-tools">
                {kind === 'medicine' && <span className="sr-only" role="status">{cart.length} items in demo cart</span>}
                <SortSelect kind={kind} value={sort} onChange={sortResults} showLabel/>
                {kind === 'medicine' && <div className="view-switch" role="group" aria-label="Results view">
                  <button type="button" aria-pressed={!listView} aria-label="Grid view" onClick={() => setListView(false)}><Icon name="grid" size={15}/></button>
                  <button type="button" aria-pressed={listView} aria-label="List view" onClick={() => setListView(true)}><Icon name="list" size={15}/></button>
                </div>}
                {cart.length > 0 && <button type="button" className="button secondary cart-button" aria-label={`View demo cart with ${cart.length} items`} onClick={() => setCartOpen(true)}><Icon name="cart" size={15}/>{cart.length}</button>}
              </div>
            </div>
            <div className={`listing-grid${listView ? ' list-view' : ''}`} aria-hidden={currentResults.length === 0 || undefined}>
              <AnimatePresence mode="popLayout">{cards}</AnimatePresence>
            </div>
            {currentResults.length === 0 && <m.div className="directory-empty" {...(kind === "ambulance" && !reduced ? servicePanel : {})}>
              <Icon name="search" size={28}/>
              <h3>{city !== 'Dhaka' ? `Sample listings are unavailable in ${city}` : 'No matching results'}</h3>
              <p>{city !== 'Dhaka' ? 'Select Dhaka to explore the sample directory.' : 'Try a different search or clear your filters.'}</p>
              {city === 'Dhaka' && <button type="button" className="button secondary" onClick={() => clearFilters(true)}>Reset search</button>}
            </m.div>}
          </section>
          {kind !== 'medicine' && city === 'Dhaka' && <DirectoryMap kind={kind} selected={selectedListing}/>}
        </div>
        {pageCount > 1 && <nav className="directory-pagination" aria-label="Result pages">
          <button type="button" aria-label="Previous page" disabled={activePage === 1} onClick={() => setPage(activePage - 1)}><Icon name="chevron" size={15}/></button>
          {Array.from({ length: pageCount }, (_, index) => <button key={index} type="button" aria-label={`Page ${index + 1}`}
            aria-current={index + 1 === activePage ? 'page' : undefined} onClick={() => setPage(index + 1)}>{index + 1}</button>)}
          <button type="button" aria-label="Next page" disabled={activePage === pageCount} onClick={() => setPage(activePage + 1)}><Icon name="chevron" size={15}/></button>
        </nav>}
      </div>
    </div>
    {detail && <ListingDetails {...detail} onClose={() => setDetail(null)}/>}
    {cartOpen && <Modal title="Demo cart" onClose={() => setCartOpen(false)}>
      <p className="demo-note">This cart is a preview. Checkout is unavailable.</p>
      {cart.length === 0 && <p>Your cart is empty.</p>}
      {listings.medicine.filter(item => cart.includes(item.id)).map(item => <div key={item.id} className="result-row">
        <span>{item.name}</span><button type="button" className="text-button" aria-label={`Remove ${item.name}`} onClick={() => setCart(previous => previous.filter(id => id !== item.id))}>Remove</button>
      </div>)}
      <div className="modal-footer"><button type="button" className="button secondary" onClick={() => setCartOpen(false)}>Close</button></div>
    </Modal>}
  </div>;
}
