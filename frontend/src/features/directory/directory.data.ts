import medicine1 from '../../assets/directory/medicine-1.webp';
import medicine2 from '../../assets/directory/medicine-2.webp';
import medicine3 from '../../assets/directory/medicine-3.webp';
import medicine4 from '../../assets/directory/medicine-4.webp';
import medicine5 from '../../assets/directory/medicine-5.webp';
import medicine6 from '../../assets/directory/medicine-6.webp';
import medicine7 from '../../assets/directory/medicine-7.webp';
import medicine8 from '../../assets/directory/medicine-8.webp';
import medicine9 from '../../assets/directory/medicine-9.webp';
import pharmacy1 from '../../assets/directory/pharmacy-1.webp';
import pharmacy2 from '../../assets/directory/pharmacy-2.webp';
import pharmacy3 from '../../assets/directory/pharmacy-3.webp';
import pharmacy4 from '../../assets/directory/pharmacy-4.webp';
import pharmacy5 from '../../assets/directory/pharmacy-5.webp';
import pharmacy6 from '../../assets/directory/pharmacy-6.webp';
import ambulance1 from '../../assets/directory/ambulance-1.webp';
import ambulance2 from '../../assets/directory/ambulance-2.webp';
import ambulance3 from '../../assets/directory/ambulance-3.webp';
import ambulance4 from '../../assets/directory/ambulance-4.webp';
import ambulance5 from '../../assets/directory/ambulance-5.webp';
import ambulance6 from '../../assets/directory/ambulance-6.webp';
import type { DirectoryKind } from './directory.types';

export type Stock = 'In Stock' | 'Low Stock' | 'Out of Stock';
export type PharmacyService = '24/7' | 'Delivery' | 'Card' | 'Consultation' | 'Prescription Support';
export type AmbulanceService = 'Basic Ambulance' | 'ICU Ambulance' | 'AC Ambulance' | 'Non-AC Ambulance';
export type AmbulanceFeature = 'ICU' | 'Oxygen' | 'Cardiac Monitor' | 'AC';

type MedicineInfo = {
  kind: 'medicine'; name: string; image?: string; generic: string; strength: string; category: string;
  price: number; oldPrice?: number; stock: Stock; prescription: boolean; provider: string; distance: number;
};
type PharmacyInfo = {
  kind: 'pharmacy'; name: string; image?: string; address: string; distance: number; rating: number; reviews: number;
  open: boolean; services: PharmacyService[]; inventory: number; freeDelivery?: boolean;
};
type AmbulanceInfo = {
  kind: 'ambulance'; name: string; image?: string; provider: string; area: string; distance: number;
  rating: number; reviews: number; available: boolean; arrival: number; price: number;
  services: AmbulanceService[]; features: AmbulanceFeature[];
};
export type Medicine = MedicineInfo & { id: string };
export type Pharmacy = PharmacyInfo & { id: string };
export type Ambulance = AmbulanceInfo & { id: string };
export type Listing = Medicine | Pharmacy | Ambulance;

type MedicineRow = [
  name: string, generic: string, strength: string, category: string, price: number, oldPrice: number | undefined,
  stock: Stock, prescription: boolean, provider: string, distance: number, image?: string,
];
const medicineRows: MedicineRow[] = [
  ['Panadol 500mg Tablet', 'Paracetamol', '500 mg', 'Pain Relief & Fever', 52, 60, 'In Stock', false, 'Labaid Pharmacy', 1.2, medicine1],
  ['Napa 500mg Tablet', 'Paracetamol', '500 mg', 'Pain Relief & Fever', 49, 56, 'In Stock', false, 'Square Pharmacy', 1.5, medicine2],
  ['Renova 20mg Tablet', 'Atorvastatin', '20 mg', 'Heart & Blood Pressure', 320, 380, 'In Stock', true, 'Beximco Pharmacy', 2.4, medicine3],
  ['Ciprofloxacin 500mg Tablet', 'Ciprofloxacin', '500 mg', 'Antibiotics', 145, 170, 'In Stock', true, 'Ibn Sina Pharmacy', 2.1, medicine4],
  ['Omeprazole 20mg Capsule', 'Omeprazole', '20 mg', 'Stomach & Digestion', 110, 125, 'In Stock', false, 'Popular Pharmacy', 1.8, medicine5],
  ['Metformin 500mg Tablet', 'Metformin', '500 mg', 'Diabetes Care', 95, 110, 'In Stock', true, 'Labaid Pharmacy', 1.3, medicine6],
  ['Amlodipine 5mg Tablet', 'Amlodipine', '5 mg', 'Heart & Blood Pressure', 70, 80, 'In Stock', true, 'Square Pharmacy', 1.9, medicine7],
  ['Cetirizine 10mg Tablet', 'Cetirizine', '10 mg', 'Allergy Relief', 40, 45, 'In Stock', false, 'Beximco Pharmacy', 2.6, medicine8],
  ['Domperidone 10mg Tablet', 'Domperidone', '10 mg', 'Stomach & Digestion', 60, 68, 'Low Stock', true, 'Ibn Sina Pharmacy', 3, medicine9],
  ['Oral Rehydration Salts', 'Oral Rehydration Salts', '1 sachet', 'Stomach & Digestion', 12, undefined, 'In Stock', false, 'Popular Pharmacy', 1.8],
  ['Amoxicillin 500mg Capsule', 'Amoxicillin', '500 mg', 'Antibiotics', 90, undefined, 'Out of Stock', true, 'HealthPlus Pharmacy', 3],
  ['Paracetamol 120mg/5mL Suspension', 'Paracetamol', '120 mg/5 mL', 'Pain Relief & Fever', 35, undefined, 'In Stock', false, 'Labaid Pharmacy', 1.2],
];

type PharmacyRow = [
  name: string, address: string, distance: number, rating: number, reviews: number, open: boolean,
  services: PharmacyService[], inventory: number, freeDelivery: boolean, image?: string,
];
const pharmacyRows: PharmacyRow[] = [
  ['Labaid Pharmacy', 'Road 5, Dhanmondi, Dhaka', 1.2, 4.6, 1248, true, ['24/7', 'Delivery', 'Card', 'Prescription Support'], 2430, true, pharmacy1],
  ['Square Pharmacy', 'Road 11, Banani, Dhaka', 1.5, 4.5, 897, true, ['24/7', 'Delivery', 'Card'], 1980, true, pharmacy2],
  ['Popular Pharmacy', 'Satmasjid Road, Dhanmondi, Dhaka', 1.8, 4.4, 763, true, ['Delivery', 'Card', 'Consultation'], 1720, false, pharmacy3],
  ['Ibn Sina Pharmacy', 'Road 27, Gulshan 1, Dhaka', 2.1, 4.5, 1032, true, ['24/7', 'Delivery', 'Card', 'Prescription Support'], 2190, true, pharmacy4],
  ['Beximco Pharmacy', 'Road 3, Mirpur, Dhaka', 2.6, 4.3, 611, true, ['Delivery', 'Card'], 1460, false, pharmacy5],
  ['HealthPlus Pharmacy', 'Block C, Bashundhara R/A, Dhaka', 3, 4.4, 529, true, ['Delivery', 'Card', 'Consultation'], 1890, false, pharmacy6],
  ['Green Cross Pharmacy', 'Lalmatia, Dhaka', 0.9, 4.2, 192, false, ['Card', 'Prescription Support'], 940, false],
  ['City Pharmacy', 'Mohammadpur, Dhaka', 4.2, 4.1, 233, true, ['Delivery', 'Card'], 860, false],
];

type AmbulanceRow = [
  name: string, provider: string, area: string, distance: number, rating: number, reviews: number, available: boolean,
  arrival: number, price: number, services: AmbulanceService[], features: AmbulanceFeature[], image?: string,
];
const equipped: AmbulanceFeature[] = ['ICU', 'Oxygen', 'Cardiac Monitor', 'AC'];
const ambulanceRows: AmbulanceRow[] = [
  ['Square Ambulance', 'Square Hospital', 'Panthapath', 1.2, 4.8, 1246, true, 12, 1200, ['ICU Ambulance', 'AC Ambulance'], equipped, ambulance1],
  ['Apollo Emergency Transport', 'Apollo Hospitals Dhaka', 'Bashundhara', 1.5, 4.7, 982, true, 15, 1500, ['ICU Ambulance', 'AC Ambulance'], equipped, ambulance2],
  ['LifeLine Ambulance', 'LifeLine Health Services', 'Dhanmondi', 1.8, 4.6, 573, true, 10, 1000, ['Basic Ambulance', 'AC Ambulance'], ['Oxygen', 'AC'], ambulance3],
  ['CityCare Ambulance', 'CityCare Hospital', 'Gulshan', 2.1, 4.5, 411, true, 14, 1100, ['ICU Ambulance', 'AC Ambulance'], equipped, ambulance4],
  ['Rapid Response EMS', 'Rapid Response EMS', 'Tejgaon', 2.5, 4.6, 698, true, 13, 1300, ['ICU Ambulance', 'AC Ambulance'], equipped, ambulance5],
  ['United Hospital Ambulance', 'United Hospital', 'Gulshan', 2.7, 4.7, 889, true, 15, 1400, ['ICU Ambulance', 'AC Ambulance'], equipped, ambulance6],
  ['Community Ambulance', 'Community Medical Center', 'Shahbagh', 3.1, 4.2, 186, true, 18, 850, ['Basic Ambulance', 'Non-AC Ambulance'], ['Oxygen']],
  ['Evercare Transport', 'Evercare Hospital', 'Bashundhara', 3.5, 4.5, 238, false, 25, 1600, ['ICU Ambulance', 'AC Ambulance'], equipped],
];

export const listings: Record<DirectoryKind, Listing[]> = {
  medicine: medicineRows.map(([name, generic, strength, category, price, oldPrice, stock, prescription, provider, distance, image], index) => ({
    id: `medicine-${index}`, kind: 'medicine', name, generic, strength, category, price, oldPrice, stock, prescription, provider, distance, image,
  })),
  pharmacy: pharmacyRows.map(([name, address, distance, rating, reviews, open, services, inventory, freeDelivery, image], index) => ({
    id: `pharmacy-${index}`, kind: 'pharmacy', name, address, distance, rating, reviews, open, services, inventory, freeDelivery, image,
  })),
  ambulance: ambulanceRows.map(([name, provider, area, distance, rating, reviews, available, arrival, price, services, features, image], index) => ({
    id: `ambulance-${index}`, kind: 'ambulance', name, provider, area, distance, rating, reviews, available, arrival, price, services, features, image,
  })),
};

const numberFormat = new Intl.NumberFormat('en-BD');
export function medicinesForPharmacy(name: string) {
  return listings.medicine.filter((item): item is Medicine => item.kind === 'medicine' && item.provider === name);
}

export const formatNumber = (value: number) => numberFormat.format(value);
export const taka = (value: number, decimals = 0) => `৳ ${value.toLocaleString('en-BD', { minimumFractionDigits: decimals, maximumFractionDigits: decimals })}`;
