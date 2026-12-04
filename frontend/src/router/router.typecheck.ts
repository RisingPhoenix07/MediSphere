import type { CurrentRoute, NavigationTarget } from './router.types';

// Compile-only contract checks. This module is outside the application import graph.
export function checkNavigation(navigate: (target: NavigationTarget) => void, route: CurrentRoute) {
  navigate({ page: 'medicines', payload: { query: 'Napa', location: 'Dhaka', inStock: true } });
  navigate({ page: 'pharmacies', payload: { location: 'Dhanmondi', radius: 3, openNow: true } });
  navigate({ page: 'ambulance', payload: { availableNow: true } });
  navigate({ page: 'blog' });

  // @ts-expect-error Unknown page.
  navigate({ page: 'appointments' });
  // @ts-expect-error Radius is numeric and limited to the distance options.
  navigate({ page: 'pharmacies', payload: { radius: '3' } });
  // @ts-expect-error Unsupported radius.
  navigate({ page: 'pharmacies', payload: { radius: 11 } });
  // @ts-expect-error The query is text.
  navigate({ page: 'medicines', payload: { query: 12 } });
  const pharmacyFilters = { location: 'Dhaka', openNow: true };
  // @ts-expect-error Pharmacy filters are invalid for medicines, even through a variable.
  navigate({ page: 'medicines', payload: pharmacyFilters });
  // @ts-expect-error Login accepts no payload.
  navigate({ page: 'login', payload: { token: 'test' } });
  // @ts-expect-error Directory indexes accept no path parameters.
  navigate({ page: 'medicines', params: { id: 'napa' } });
  // @ts-expect-error Availability flags are boolean.
  navigate({ page: 'ambulance', payload: { availableNow: 'true' } });

  if (route.page === 'pharmacies') {
    const radius: number | undefined = route.payload?.radius;
    // @ts-expect-error A pharmacy route cannot have an inStock parameter.
    const stock = route.payload?.inStock;
    return { radius, stock };
  }
}
