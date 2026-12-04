import type { Listing } from './directory.data';
import type { DirectoryKind } from './directory.types';
import { searchRadii } from './public-locations';

type Choice = { label: string; matches: (listing: Listing) => boolean };
export type FilterGroup = { label: string; single?: boolean; choices: Choice[]; preview?: number };

const medicineCategories = [
  'Pain Relief & Fever', 'Antibiotics', 'Diabetes Care', 'Heart & Blood Pressure', 'Stomach & Digestion', 'Allergy Relief',
];

export const availabilityLabels = {
  inStock: 'In Stock Only', outOfStock: 'Out of Stock', openNow: 'Open Now', availableNow: 'Available Now',
};
export const distanceLabel = (distance: number) => `Within ${distance} km`;

export const filters: Record<DirectoryKind, FilterGroup[]> = {
  medicine: [
    { label: 'Category', preview: 5, choices: medicineCategories.map(label => ({ label, matches: item => item.kind === 'medicine' && item.category === label })) },
    { label: 'Availability', single: true, choices: [
      { label: 'All Medicines', matches: () => true },
      { label: availabilityLabels.inStock, matches: item => item.kind === 'medicine' && item.stock !== 'Out of Stock' },
      { label: availabilityLabels.outOfStock, matches: item => item.kind === 'medicine' && item.stock === 'Out of Stock' },
    ] },
    { label: 'Prescription Required', choices: [
      { label: 'Prescription Required', matches: item => item.kind === 'medicine' && item.prescription },
      { label: 'No Prescription Required', matches: item => item.kind === 'medicine' && !item.prescription },
    ] },
    { label: 'Discount', choices: [
      { label: 'On Discount Only', matches: item => item.kind === 'medicine' && item.oldPrice !== undefined },
    ] },
  ],
  pharmacy: [
    { label: 'Distance', single: true, choices: [
      { label: 'Any distance', matches: () => true },
      ...searchRadii.map(distance => ({ label: distanceLabel(distance), matches: (item: Listing) => item.distance <= distance })),
    ] },
    { label: 'Availability', choices: [
      { label: availabilityLabels.openNow, matches: item => item.kind === 'pharmacy' && item.open },
      { label: '24/7', matches: item => item.kind === 'pharmacy' && item.services.includes('24/7') },
      { label: 'Prescription Support', matches: item => item.kind === 'pharmacy' && item.services.includes('Prescription Support') },
    ] },
    { label: 'Services', choices: [
      { label: 'Home Delivery', matches: item => item.kind === 'pharmacy' && item.services.includes('Delivery') },
      { label: 'Card Payment', matches: item => item.kind === 'pharmacy' && item.services.includes('Card') },
      { label: 'Consultation', matches: item => item.kind === 'pharmacy' && item.services.includes('Consultation') },
    ] },
    { label: 'Ratings', single: true, choices: [
      { label: 'Any rating', matches: () => true },
      ...[4.5, 4, 3.5].map(rating => ({ label: `${rating.toFixed(1)}+`, matches: (item: Listing) => item.kind === 'pharmacy' && item.rating >= rating })),
    ] },
  ],
  ambulance: [
    { label: 'Service Type', choices: (['Basic Ambulance', 'ICU Ambulance', 'AC Ambulance', 'Non-AC Ambulance'] as const)
      .map(label => ({ label, matches: item => item.kind === 'ambulance' && item.services.includes(label) })) },
    { label: 'Availability', choices: [
      { label: availabilityLabels.availableNow, matches: item => item.kind === 'ambulance' && item.available },
      { label: 'Within 15 min', matches: item => item.kind === 'ambulance' && item.available && item.arrival <= 15 },
      { label: 'Scheduled Booking', matches: item => item.kind === 'ambulance' && !item.available },
    ] },
    { label: 'Hospital Affiliation', choices: ['Apollo Hospitals Dhaka', 'Square Hospital', 'United Hospital', 'Evercare Hospital', 'Others']
      .map((label, index, providers) => ({
        label, matches: item => item.kind === 'ambulance' && (index === providers.length - 1 ? !providers.includes(item.provider) : label === item.provider),
      })) },
  ],
};

export const priceLimits = { medicine: [0, 5000], ambulance: [850, 5000] } as const;
export type SelectedFilters = Record<string, string[]>;

const sortByDistance = { label: 'Nearest First', compare: (first: Listing, second: Listing) => first.distance - second.distance };
const sortByPrice = { label: 'Lowest Price', compare: (first: Listing, second: Listing) => 'price' in first && 'price' in second ? first.price - second.price : 0 };
export const sorts: Record<DirectoryKind, { label: string; compare: (first: Listing, second: Listing) => number }[]> = {
  medicine: [sortByPrice, sortByDistance],
  pharmacy: [sortByDistance, { label: 'Highest Rated', compare: (first, second) => first.kind === 'pharmacy' && second.kind === 'pharmacy' ? second.rating - first.rating : 0 }],
  ambulance: [sortByDistance, { ...sortByPrice, label: 'Lowest Fare' },
    { label: 'Fastest Arrival', compare: (first, second) => first.kind === 'ambulance' && second.kind === 'ambulance' ? first.arrival - second.arrival : 0 }],
};
