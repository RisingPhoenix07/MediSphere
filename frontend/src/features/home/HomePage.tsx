import { useState } from 'react';
import { useRouterStore } from '../../router/RouterProvider';
import type { NavigationTarget } from '../../router/router.types';
import type { City } from '../directory/public-locations';
import ActionDialog from './ActionDialog';
import Hero from './Hero';
import FeatureShowcase from './showcase/FeatureShowcase';

export function medicineSearchTarget(query: string, city: City): NavigationTarget {
  return { page: 'medicines', payload: { query, location: city } };
}

export default function HomePage({ city, query, onQueryChange }: {
  city: City;
  query: string;
  onQueryChange: (query: string) => void;
}) {
  const { navigate } = useRouterStore();
  const [prescriptionOpen, setPrescriptionOpen] = useState(false);
  const [ambientPaused, setAmbientPaused] = useState(false);
  const openPrescription = () => setPrescriptionOpen(true);
  return <>
    <Hero query={query} onQueryChange={onQueryChange} onSearch={value => navigate(medicineSearchTarget(value, city))}
      onPrescription={openPrescription} ambientPaused={ambientPaused} onToggleAmbient={() => setAmbientPaused(value => !value)}/>
    <FeatureShowcase onPrescription={openPrescription} paused={ambientPaused}/>
    {prescriptionOpen && <ActionDialog onClose={() => setPrescriptionOpen(false)}/>}
  </>;
}
