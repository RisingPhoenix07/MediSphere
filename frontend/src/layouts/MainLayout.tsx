import { useCallback, useState, useSyncExternalStore } from 'react';
import type { ReactNode } from 'react';
import Header from '../components/Header';
import { locationCity } from '../features/directory/public-locations';
import type { City } from '../features/directory/public-locations';
import { useCurrentPage, useRouterStore } from '../router/RouterProvider';

export default function MainLayout({ children }: { children: (city: City) => ReactNode }) {
  const router = useRouterStore();
  const page = useCurrentPage();
  const getLocation = () => {
    const { route } = router.getSnapshot();
    return route.page === 'medicines' || route.page === 'pharmacies' || route.page === 'ambulance'
      ? route.payload?.location : undefined;
  };
  const routeLocation = useSyncExternalStore(router.subscribe, getLocation, getLocation);
  const [preferredCity, setPreferredCity] = useState<City>('Dhaka');
  const city = locationCity(routeLocation, preferredCity);

  const selectCity = useCallback((next: City) => {
    setPreferredCity(next);
    const { route, localQuery } = router.getSnapshot();
    if (route.page === 'medicines') {
      router.replace({ page: route.page, payload: { ...route.payload, query: route.payload?.query ?? localQuery, location: next } });
    } else if (route.page === 'pharmacies') {
      router.replace({ page: route.page, payload: { ...route.payload, location: next } });
    } else if (route.page === 'ambulance') {
      router.replace({ page: route.page, payload: { ...route.payload, location: next } });
    }
  }, [router]);

  return <>
    <a className="skip-link" href="#main">Skip to content</a>
    <Header city={city} onCityChange={selectCity}/>
    <main id="main" tabIndex={-1}>{children(city)}</main>
    <footer className="container site-footer" hidden={page === 'medicines' || page === 'pharmacies' || page === 'ambulance'}>
      <span>© {new Date().getFullYear()} MediSphere</span><span>Healthcare platform · Frontend prototype</span>
    </footer>
  </>;
}
