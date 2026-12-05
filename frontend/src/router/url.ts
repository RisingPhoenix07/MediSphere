import { bloodViews } from '../features/blood/options';
import { publicLocation, searchRadii } from '../features/directory/public-locations';
import { normalizeMedicineText, publicMedicineQuery } from '../features/directory/public-medicines';
import { formatPath, legacyMedicinePath, matchRoute, normalizePath, routes } from './routes';
import type { CurrentRoute, NavigationTarget, PayloadInput } from './router.types';

function boolean(value: string | null) {
  return value === 'true' ? true : value === 'false' ? false : undefined;
}

function oneValue(params: URLSearchParams, key: string) {
  const values = params.getAll(key);
  return values.length === 1 ? values[0] : null;
}

export function readRoute(url: URL): CurrentRoute {
  const match = matchRoute(url.pathname);
  if (!match) return { page: 'notFound', pathname: normalizePath(url.pathname), params: {}, payload: undefined };

  const { page, params } = match;
  const meta = { pathname: isLegacyMedicineUrl(url) ? routes.medicines.path : normalizePath(url.pathname), params };
  const get = (key: string) => oneValue(url.searchParams, key);
  if (page === 'medicines') {
    const query = get('query') ?? (url.searchParams.has('query') ? null : get('q'));
    return { ...meta, page, payload: { query: publicMedicineQuery(query), location: publicLocation(get('location')), inStock: boolean(get('inStock')) } };
  }
  if (page === 'pharmacies') {
    const radius = get('radius');
    return { ...meta, page, payload: { location: publicLocation(get('location')), radius: searchRadii.find(value => String(value) === radius), openNow: boolean(get('openNow')) } };
  }
  if (page === 'ambulance') {
    return { ...meta, page, payload: { location: publicLocation(get('location')), availableNow: boolean(get('availableNow')) } };
  }
  if (page === 'blood') return { ...meta, page, payload: { view: bloodViews.find(view => view === get('view')) } };
  return { ...meta, page, payload: undefined };
}

function routeQuery(target: PayloadInput, identity = false) {
  const params = new URLSearchParams();
  const put = (key: string, value: boolean | string | number | undefined) => {
    if (value !== undefined) params.set(key, String(value));
  };
  if (target.page === 'medicines') {
    const query = publicMedicineQuery(target.payload?.query);
    put('query', query && identity ? normalizeMedicineText(query) : query);
  }
  put('location', publicLocation(target.payload?.location));
  if (target.page === 'medicines' && typeof target.payload?.inStock === 'boolean') put('inStock', target.payload.inStock);
  if (target.page === 'blood') put('view', bloodViews.find(view => view === target.payload?.view));
  if (target.page === 'pharmacies') {
    put('radius', searchRadii.find(radius => radius === target.payload?.radius));
    if (typeof target.payload?.openNow === 'boolean') put('openNow', target.payload.openNow);
  }
  if (target.page === 'ambulance' && typeof target.payload?.availableNow === 'boolean') put('availableNow', target.payload.availableNow);
  const query = params.toString();
  return query ? `?${query}` : '';
}

export function routeHref(target: NavigationTarget) {
  return formatPath(routes[target.page].path, target.params) + routeQuery(target);
}

export function canonicalHref(route: CurrentRoute) {
  return route.page === 'notFound' ? route.pathname : route.pathname + routeQuery(route);
}

export function routeIdentity(route: CurrentRoute) {
  return route.page === 'notFound' ? route.pathname : route.pathname + routeQuery(route, true);
}

function isLegacyMedicineUrl(url: URL) {
  return normalizePath(url.pathname) === legacyMedicinePath;
}
