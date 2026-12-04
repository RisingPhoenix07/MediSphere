import { useRouterStore } from '../../router/RouterProvider';
import type { CurrentRoute, RoutePayloads } from '../../router/router.types';
import { searchRadii } from './public-locations';
import DirectoryPage from './DirectoryPage';
import { availabilityLabels, distanceLabel } from './directory.filters';
import type { City } from './public-locations';

type DirectoryRoute = Extract<CurrentRoute, { page: 'medicines' | 'pharmacies' | 'ambulance' }>;

export default function DirectoryRoute({ city, route, localQuery }: { city: City; route: DirectoryRoute; localQuery: string }) {
  const router = useRouterStore();
  if (route.page === 'medicines') {
    const query = route.payload?.query ?? localQuery;
    const inStock = route.payload?.inStock;
    const label = inStock === true ? availabilityLabels.inStock : inStock === false ? availabilityLabels.outOfStock : undefined;
    const replace = (update: RoutePayloads['medicines']) => router.replace({ page: 'medicines', payload: { ...route.payload, query, ...update } });

    return <DirectoryPage kind="medicine" city={city} routeQuery={query} availability={label}
      onSearch={value => router.navigate({ page: 'medicines', payload: { ...route.payload, query: value } }, { scroll: false })}
      onAvailability={values => {
        replace({ inStock: values.includes(availabilityLabels.inStock) ? true : values.includes(availabilityLabels.outOfStock) ? false : undefined });
        return [];
      }}
      onClearRouteFilters={resetSearch => replace({ inStock: undefined, query: resetSearch ? undefined : query })}/>;
  }

  const location = route.payload?.location;
  const area = location && location !== city && location !== 'ঢাকা' ? location : undefined;
  if (route.page === 'pharmacies') {
    const { openNow, radius } = route.payload ?? {};
    const replace = (update: RoutePayloads['pharmacies']) => router.replace({ page: 'pharmacies', payload: { ...route.payload, ...update } });

    return <DirectoryPage kind="pharmacy" city={city} area={area} availability={openNow ? availabilityLabels.openNow : undefined}
      distance={radius ? distanceLabel(radius) : undefined}
      onDistance={values => replace({ radius: searchRadii.find(value => values.includes(distanceLabel(value))) })}
      onAvailability={values => {
        const open = values.includes(availabilityLabels.openNow);
        if (open !== Boolean(openNow)) replace({ openNow: open || undefined });
        return values.filter(value => value !== availabilityLabels.openNow);
      }}
      onClearRouteFilters={() => replace({ openNow: undefined, radius: undefined })}/>;
  }

  const { availableNow } = route.payload ?? {};
  const replace = (value?: boolean) => router.replace({ page: 'ambulance', payload: { ...route.payload, availableNow: value } });
  return <DirectoryPage kind="ambulance" city={city} area={area} availability={availableNow ? availabilityLabels.availableNow : undefined}
    onAvailability={values => {
      const available = values.includes(availabilityLabels.availableNow);
      if (available !== Boolean(availableNow)) replace(available || undefined);
      return values.filter(value => value !== availabilityLabels.availableNow);
    }}
    onClearRouteFilters={() => replace()}/>;
}
