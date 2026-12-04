import { useContext, useRef } from 'react';
import type { Ref } from 'react';
import { useInView, useIsPresent } from 'motion/react';
import * as m from 'motion/react-m';
import { MotionSettings } from '../../motion/MotionProvider';
import { tween } from '../../motion/tokens';
import Icon from '../../components/Icon';
import type { IconName } from '../../components/Icon';
import { formatNumber, taka } from './directory.data';
import type { Ambulance, Listing, Medicine, Pharmacy } from './directory.data';

const listingIcons: Record<Listing['kind'], IconName> = { medicine: 'pill', pharmacy: 'store', ambulance: 'ambulance' };
const serviceIcons: Record<string, IconName> = {
  '24/7': 'clock', Delivery: 'truck', Card: 'card', Consultation: 'user', ICU: 'box', Oxygen: 'drop', 'Cardiac Monitor': 'heart', AC: 'snow',
};

function Rating({ rating, reviews }: { rating: number; reviews: number }) {
  return <span className="listing-rating"><Icon name="star" size={12}/><strong>{rating.toFixed(1)}</strong> ({formatNumber(reviews)})</span>;
}

function ServiceTags({ labels }: { labels: string[] }) {
  return <div className="listing-tags">{labels.map(label => <span key={label}><Icon name={serviceIcons[label] ?? 'check'} size={12}/>{label}</span>)}</div>;
}

function MedicineSummary({ item }: { item: Medicine }) {
  return <div className="listing-info">
    <h3>{item.name}</h3>
    <p>Generic: {item.generic}</p>
    <p>Strength: {item.strength}</p>
    <div className="listing-price">
      <strong>{taka(item.price, 2)}</strong>
      {item.oldPrice && <><del>{taka(item.oldPrice, 2)}</del><span className="listing-badge">{Math.round((1 - item.price / item.oldPrice) * 100)}% Off</span></>}
    </div>
    <span className={`listing-badge stock ${item.stock === 'Low Stock' ? 'low' : item.stock === 'Out of Stock' ? 'inactive' : ''}`}>{item.stock}</span>
  </div>;
}

function PharmacySummary({ item }: { item: Pharmacy }) {
  return <div className="listing-info">
    <div className="listing-title"><h3>{item.name}</h3><span className={`listing-badge ${item.open ? '' : 'inactive'}`}>{item.open ? 'Open Now' : 'Closed'}</span></div>
    <div className="listing-meta"><Rating rating={item.rating} reviews={item.reviews}/><span><Icon name="pin" size={12}/>{item.distance} km</span></div>
    <p className="with-icon"><Icon name="pin" size={12}/>{item.address}</p>
    <ServiceTags labels={item.services.filter(service => service !== 'Prescription Support')}/>
    <p className="with-icon"><Icon name="box" size={12}/>{formatNumber(item.inventory)}+ medicines in stock</p>
  </div>;
}

function AmbulanceSummary({ item }: { item: Ambulance }) {
  return <div className="listing-info">
    <div className="listing-title"><h3>{item.name}</h3><span className={`listing-badge ${item.available ? '' : 'inactive'}`}>{item.available ? 'Available Now' : 'Scheduled'}</span></div>
    <Rating rating={item.rating} reviews={item.reviews}/>
    <p className="with-icon"><Icon name="building" size={12}/>{item.provider}</p>
    <ServiceTags labels={item.features}/>
  </div>;
}

export default function ListingCard({ item, onDetails, onPrimary, inCart, selected, entranceIndex = 0, ref }: {
  item: Listing; onDetails: () => void; onPrimary: () => void; inCart: boolean; selected: boolean; entranceIndex?: number; ref?: Ref<HTMLElement>;
}) {
  const { reduced } = useContext(MotionSettings);
  const article = useRef<HTMLElement>(null);
  const animated = !reduced && item.kind !== 'ambulance';
  const visible = useInView(article);
  const present = useIsPresent();
  const action = {
    medicine: { label: inCart ? 'In Cart' : 'Add to Cart', icon: 'cart' },
    pharmacy: { label: 'Get Directions', icon: 'navigate' },
    ambulance: { label: item.kind === 'ambulance' && !item.available ? 'View Booking' : 'Request Now' },
  } as const;
  const primary = action[item.kind];
  return <m.article ref={node => {
    article.current = animated ? node : null;
    if (typeof ref === 'function') ref(node);
    else if (ref) ref.current = node;
  }} inert={!present} className={`listing-card ${item.kind}-card${selected ? ' is-selected' : ''}`}
    layout={animated && visible ? 'position' : false}
    transition={{ layout: tween('layout'), opacity: tween('standard'), y: tween('standard'), delay: item.kind === 'medicine' ? entranceIndex * .035 : 0 }}
    initial={animated ? { opacity: 0, y: item.kind === 'medicine' ? 12 : 0 } : false} animate={{ opacity: 1, y: 0 }}
    whileHover={item.kind === 'medicine' && !reduced ? { y: -3, transition: tween('micro') } : undefined}
    exit={animated && visible ? { opacity: 0, transition: tween('micro') } : undefined}>
    {item.image ? <div className="listing-image"><img src={item.image} alt="" width={144} height={104}/></div> :
      <div className="listing-image image-placeholder"><Icon name={listingIcons[item.kind]} size={30}/></div>}
    {item.kind === 'medicine' ? <MedicineSummary item={item}/> :
      item.kind === 'pharmacy' ? <PharmacySummary item={item}/> : <>
        <AmbulanceSummary item={item}/>
        <div className="ambulance-fare">
          <span className="arrival-badge"><Icon name="clock" size={12}/>{item.arrival} min</span>
          <span><strong>{taka(item.price)}</strong><small>Est. fare</small></span>
          <span className="with-icon demo-contact"><Icon name="phone" size={13}/> Demo contact</span>
        </div>
      </>}
    {item.kind === 'medicine' && <div className="listing-provider listing-meta">
      <span><Icon name="store" size={13}/>{item.provider}</span><span><Icon name="pin" size={12}/>{item.distance} km</span>
    </div>}
    <div className="listing-buttons">
      <m.button className="button secondary" type="button" onClick={onDetails} whileTap={item.kind === 'medicine' && !reduced ? { scale: .97 } : undefined}>View Details<span className="sr-only"> for {item.name}</span></m.button>
      <m.button data-in-cart={item.kind === "medicine" && inCart || undefined} aria-pressed={item.kind === "pharmacy" ? selected : undefined}
        className={`button ${item.kind === 'ambulance' ? 'danger' : 'primary'}`} type="button" onClick={onPrimary}
        whileTap={item.kind === 'medicine' && !reduced ? { scale: .97 } : undefined}
        disabled={item.kind === 'medicine' && item.stock === 'Out of Stock'}>
        {'icon' in primary && <m.span key={item.kind === 'medicine' && inCart ? 'confirmed' : 'default'}
          className="listing-action-icon" initial={item.kind === 'medicine' && inCart && !reduced ? { scale: .6, opacity: 0 } : false}
          animate={{ scale: 1, opacity: 1 }} transition={tween('micro')}><Icon name={item.kind === 'medicine' && inCart ? 'check' : primary.icon} size={13}/></m.span>}
        {item.kind === 'medicine' && item.stock === 'Out of Stock' ? 'Unavailable' : primary.label}<span className="sr-only"> for {item.name}</span>
      </m.button>
    </div>
  </m.article>;
}
