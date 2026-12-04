import { formatNumber, medicinesForPharmacy, taka } from './directory.data';
import type { Pharmacy } from './directory.data';

export default function PharmacyDetails({ item }: { item: Pharmacy }) {
  const medicines = medicinesForPharmacy(item.name);

  return <div className="pharmacy-details">
    <dl className="pharmacy-facts">
      <div><dt>Address</dt><dd>{item.address}</dd></div>
      <div><dt>Distance</dt><dd>{item.distance} km in the sample listing</dd></div>
      <div><dt>Hours in the sample</dt><dd>{item.services.includes('24/7') ? 'Listed as 24 hours' : 'Hours unavailable'}</dd></div>
      <div><dt>Delivery</dt><dd>{item.freeDelivery ? 'Listed as free' : item.services.includes('Delivery') ? 'Listed; fees unavailable' : 'Not listed'}</dd></div>
      <div><dt>Rating</dt><dd>{item.rating.toFixed(1)} out of 5 · {formatNumber(item.reviews)} sample reviews</dd></div>
      <div><dt>Other services</dt><dd>{item.services.filter(service => service !== '24/7' && service !== 'Delivery').join(', ') || 'No other services listed'}</dd></div>
    </dl>
    <h3>Medicines in the sample directory</h3>
    {medicines.length > 0 ? <ul className="pharmacy-medicines">
      {medicines.map(medicine => <li key={medicine.id}>
        <div><strong>{medicine.name}</strong><span>{medicine.generic} · {medicine.strength}</span></div>
        <div><strong>{taka(medicine.price, 2)}</strong><span>{medicine.stock}</span></div>
      </li>)}
    </ul> : <p>No sample medicines are linked to this pharmacy.</p>}
    <p className="pharmacy-confirm">Confirm hours, prices, stock, and delivery with the pharmacy before visiting or ordering.</p>
  </div>;
}
