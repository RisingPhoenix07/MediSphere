import type { IconName } from '../../components/Icon';
import type { DirectoryPageName } from '../../router/routes';
export const services: { action: DirectoryPageName | 'prescription'; icon: IconName; title: string; description: string; color: string }[] = [
  { action: 'medicines', icon: 'pill', title: 'Find Medicine', description: 'Search medicines, check prices and availability.', color: 'blue' },
  { action: 'pharmacies', icon: 'store', title: 'Nearby Pharmacies', description: 'Locate pharmacies around you and check stock.', color: 'green' },
  { action: 'ambulance', icon: 'ambulance', title: 'Get an Ambulance', description: 'Find ambulance services near your location.', color: 'red' },
  { action: 'prescription', icon: 'file', title: 'Upload Prescription', description: 'Find medicines from a photo of your prescription.', color: 'purple' },
];
export const benefits: { icon: IconName; title: string; description: string }[] = [
  { icon: 'shield', title: 'Pharmacy Discovery', description: 'Find local pharmacy partners' },
  { icon: 'tag', title: 'Compare Prices', description: 'Explore prices and discounts' },
  { icon: 'bolt', title: 'Ambulance Access', description: 'Find nearby service providers' },
  { icon: 'users', title: 'Medicine Availability', description: 'Search across pharmacies' },
];
