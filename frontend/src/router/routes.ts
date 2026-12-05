export const routes = {
  home: { path: '/', title: 'Your local healthcare partner' },
  medicines: { path: '/medicines', title: 'Find Medicine' },
  pharmacies: { path: '/pharmacies', title: 'Pharmacies' },
  ambulance: { path: '/ambulance', title: 'Ambulance' },
  blood: { path: '/blood-donation', title: 'Blood Donation' },
  blog: { path: '/blog', title: 'Health Blog' },
  login: { path: '/login', title: 'Log In' },
} as const;

export type Page = keyof typeof routes;
export type DirectoryPageName = 'medicines' | 'pharmacies' | 'ambulance';

export const legacyMedicinePath = '/find-medicine';

export function normalizePath(path: string) {
  return path.replace(/\/+$/, '') || '/';
}

const publicId = /^[\p{L}\p{N}][\p{L}\p{N}\p{M}_-]{0,79}$/u;

export function matchPath(pattern: string, pathname: string): Readonly<Record<string, string>> | null {
  const path = normalizePath(pathname);
  if (!pattern.includes('/:')) return path === pattern ? {} : null;

  const segments = path.split('/');
  const parts = pattern.split('/');
  if (segments.length !== parts.length) return null;

  const params: Record<string, string> = {};
  for (const [index, part] of parts.entries()) {
    const segment = segments[index];
    if (!part.startsWith(':')) {
      if (segment !== part) return null;
      continue;
    }
    try {
      const value = decodeURIComponent(segment);
      if (!publicId.test(value)) return null;
      params[part.slice(1)] = value;
    } catch {
      return null;
    }
  }
  return params;
}

export const routeEntries = Object.entries(routes) as [Page, (typeof routes)[Page]][];

export function matchRoute(pathname: string) {
  const path = normalizePath(pathname);
  if (path === legacyMedicinePath) return { page: 'medicines' as const, params: {} };
  for (const [page, { path: pattern }] of routeEntries) {
    const params = matchPath(pattern, path);
    if (params) return { page, params };
  }
  return null;
}

export function formatPath(pattern: string, params?: Readonly<Record<string, string>>) {
  return pattern.replace(/\/:([^/]+)/g, (_, key: string) => {
    const value = params?.[key];
    if (!value || !publicId.test(value)) throw new Error('Invalid public route identifier');
    return '/' + encodeURIComponent(value);
  });
}
