import { routes } from './routes';
import type { CurrentRoute, NavigateOptions, NavigationTarget } from './router.types';
import { canonicalHref, readRoute, routeHref, routeIdentity } from './url';

type Browser = {
  location: Pick<Location, 'href' | 'origin' | 'pathname' | 'search' | 'hash'>;
  history: Pick<History, 'scrollRestoration' | 'pushState' | 'replaceState' | 'back' | 'forward'> & { readonly state: unknown };
  addEventListener(type: 'popstate', listener: () => void): void;
  removeEventListener(type: 'popstate', listener: () => void): void;
  readonly scrollX: number;
  readonly scrollY: number;
};
type Viewport = { x: number; y: number };
type Snapshot = {
  route: CurrentRoute;
  localQuery: string;
  viewport?: Viewport;
  focus: boolean;
};

const top: Viewport = { x: 0, y: 0 };

function entryFrom(state: unknown) {
  if (state && typeof state === 'object' && 'medisphereEntry' in state && typeof state.medisphereEntry === 'string') {
    return state.medisphereEntry;
  }
  return undefined;
}

export function createRouter(browser: Browser, basePath = '') {
  const { history, location } = browser;
  function readLocation(href: string) {
    const url = new URL(href);
    if (basePath && (url.pathname === basePath || url.pathname.startsWith(basePath + '/'))) {
      url.pathname = url.pathname.slice(basePath.length) || '/';
    }
    return readRoute(url);
  }

  function withBase(href: string) {
    if (!basePath) return href;
    const queryIndex = href.indexOf('?');
    const pathname = queryIndex === -1 ? href : href.slice(0, queryIndex);
    const query = queryIndex === -1 ? '' : href.slice(queryIndex);
    return basePath + pathname + (pathname.endsWith('/') ? '' : '/') + query;
  }

  const hrefFor = (target: NavigationTarget) => withBase(routeHref(target));
  const listeners = new Set<() => void>();
  const positions = new Map<string, Viewport>();
  const session = Math.random().toString(36).slice(2);
  let serial = 0;
  const nextEntry = () => `${session}-${++serial}`;
  let entry = entryFrom(history.state) ?? nextEntry();
  let snapshot: Snapshot = { route: readLocation(location.href), localQuery: '', focus: false };
  let identity = routeIdentity(snapshot.route);

  function rememberScroll() {
    positions.delete(entry);
    positions.set(entry, { x: browser.scrollX, y: browser.scrollY });
    if (positions.size > 100) {
      const oldest = positions.keys().next();
      if (!oldest.done) positions.delete(oldest.value);
    }
  }

  function publish(next: Snapshot) {
    snapshot = next;
    for (const listen of listeners) listen();
  }

  function syncEntry() {
    const href = withBase(canonicalHref(snapshot.route)) + location.hash;
    if (entryFrom(history.state) !== entry || href !== location.pathname + location.search + location.hash) {
      history.replaceState({ medisphereEntry: entry }, '', location.origin + href);
    }
  }

  function pop() {
    const previous = snapshot.route;
    const nextEntryId = entryFrom(history.state) ?? nextEntry();
    const restore = nextEntryId === entry ? undefined : positions.get(nextEntryId);
    if (nextEntryId !== entry) rememberScroll();
    entry = nextEntryId;
    const route = readLocation(location.href);
    identity = routeIdentity(route);
    const focus = previous.pathname !== route.pathname;
    publish({ route, localQuery: '', focus, viewport: restore ?? (focus && !location.hash ? top : undefined) });
    syncEntry();
  }

  function change(target: NavigationTarget, options: NavigateOptions, replace: boolean) {
    const href = hrefFor(target);
    const route = readLocation(new URL(href, location.href).href);
    // Free text stays in this snapshot only. History entries contain just a scroll key.
    const localQuery = target.page === 'medicines' && route.page === 'medicines' && !route.payload?.query ?
      (target.payload?.query?.trim().slice(0, 100) ?? '') : '';
    const nextIdentity = routeIdentity(route);
    const same = nextIdentity === identity;
    if (same && snapshot.localQuery === localQuery) return;

    const focus = snapshot.route.pathname !== route.pathname;
    const viewport = (options.scroll ?? (!replace || focus)) ? top : undefined;
    if (!same) {
      if (replace) history.replaceState({ medisphereEntry: entry }, '', href);
      else {
        rememberScroll();
        const id = nextEntry();
        history.pushState({ medisphereEntry: id }, '', href);
        entry = id;
      }
      identity = nextIdentity;
    }
    publish({ route: same ? snapshot.route : route, localQuery, focus, viewport });
  }

  return {
    hrefFor,
    getSnapshot: () => snapshot,
    subscribe(listener: () => void) {
      listeners.add(listener);
      return () => { listeners.delete(listener); };
    },
    connect() {
      const restoration = history.scrollRestoration;
      history.scrollRestoration = 'manual';
      syncEntry();
      browser.addEventListener('popstate', pop);
      return () => {
        browser.removeEventListener('popstate', pop);
        history.scrollRestoration = restoration;
      };
    },
    navigate: (target: NavigationTarget, options: NavigateOptions = {}) => change(target, options, false),
    replace: (target: NavigationTarget, options: NavigateOptions = {}) => change(target, options, true),
    back: () => history.back(),
    forward: () => history.forward(),
    getTitle: () => snapshot.route.page === 'notFound' ? 'Page Not Found' : routes[snapshot.route.page].title,
  };
}

export type RouterStore = ReturnType<typeof createRouter>;
