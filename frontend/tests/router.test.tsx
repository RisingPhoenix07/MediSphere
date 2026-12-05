import { describe, expect, test } from 'bun:test';
import { renderToStaticMarkup } from 'react-dom/server';
import { isPageRequest } from '../scripts/page-requests';
import { staticHome } from '../scripts/static-home';
import App from '../src/App';
import { bloodViews } from '../src/features/blood/options';
import DirectoryRoute from '../src/features/directory/DirectoryRoute';
import { nearbySupportedCity } from '../src/features/directory/city-proximity';
import HomePage, { medicineSearchTarget } from '../src/features/home/HomePage';
import Link, { isPlainLinkClick } from '../src/router/Link';
import { RouterProvider } from '../src/router/RouterProvider';
import { createRouter } from '../src/router/history';
import { formatPath, legacyMedicinePath, matchPath, routeEntries } from '../src/router/routes';
import { canonicalHref, readRoute, routeHref } from '../src/router/url';

const origin = 'https://medisphere.test';
const url = (path: string) => new URL(path, origin);

test('location detection selects a nearby supported city only for usable coordinates', () => {
  expect(nearbySupportedCity({ latitude: 23.815, longitude: 90.41, accuracy: 50 })).toBe('Dhaka');
  expect(nearbySupportedCity({ latitude: 22.35, longitude: 91.8, accuracy: 50 })).toBe('Chattogram');
  expect(nearbySupportedCity({ latitude: 23.815, longitude: 90.41, accuracy: 20_000 })).toBeUndefined();
  expect(nearbySupportedCity({ latitude: 0, longitude: 0, accuracy: 25 })).toBeUndefined();
});

function browserAt(path: string, preferredHistoryState: unknown = null) {
  const entries = [{ url: url(path), state: preferredHistoryState }];
  const listeners = new Set<() => void>();
  let index = 0;
  let pushes = 0;
  let replacements = 0;

  function move(amount: number) {
    const next = index + amount;
    if (!entries[next]) return;
    index = next;
    for (const listen of listeners) listen();
  }

  const browser = {
    scrollX: 0,
    scrollY: 0,
    location: {
      get href() { return entries[index].url.href; },
      get origin() { return entries[index].url.origin; },
      get pathname() { return entries[index].url.pathname; },
      get search() { return entries[index].url.search; },
      get hash() { return entries[index].url.hash; },
    },
    history: {
      get state(): unknown { return entries[index].state; },
      scrollRestoration: 'auto' as ScrollRestoration,
      pushState(state: unknown, _unused: string, target?: string | URL | null) {
        const next = new URL(target ?? browser.location.href, browser.location.href);
        index++;
        entries.splice(index, entries.length - index, { url: next, state });
        pushes++;
      },
      replaceState(state: unknown, _unused: string, target?: string | URL | null) {
        entries[index] = { url: new URL(target ?? browser.location.href, browser.location.href), state };
        replacements++;
      },
      back: () => move(-1),
      forward: () => move(1),
    },
    addEventListener(_type: 'popstate', callback: () => void) { listeners.add(callback); },
    removeEventListener(_type: 'popstate', callback: () => void) { listeners.delete(callback); },
  };
  return { browser, counts: () => ({ pushes, replacements, listeners: listeners.size }) };
}

describe('route URLs', () => {
  test('serialize structured medicine and pharmacy URLs', () => {
    expect(routeHref({ page: 'medicines', payload: { query: 'Napa', location: 'Dhaka', inStock: true } }))
      .toBe('/medicines?query=Napa&location=Dhaka&inStock=true');
    expect(routeHref({ page: 'pharmacies', payload: { location: 'Dhanmondi', radius: 3, openNow: true } }))
      .toBe('/pharmacies?location=Dhanmondi&radius=3&openNow=true');
  });

  test('round trips spaces, Unicode, and explicit false flags', () => {
    const href = routeHref({ page: 'medicines', payload: { query: 'Paracetamol 500 mg', location: 'ঢাকা', inStock: false } });
    expect(href).toContain('query=Paracetamol+500+mg');
    expect(href).toContain('location=%');
    expect(readRoute(url(href)).payload).toEqual({ query: 'Paracetamol 500 mg', location: 'ঢাকা', inStock: false });
  });

  test('drops unknown, duplicate, malformed and private parameters', () => {
    const route = readRoute(url('/pharmacies?radius=3&radius=5&openNow=0&location=%E0%A4%A&token=example'));
    expect(route.payload).toEqual({ radius: undefined, openNow: undefined, location: undefined });
    expect(canonicalHref(route)).toBe('/pharmacies');
    expect(canonicalHref(readRoute(url('/medicines?query=Napa+patient-data&inStock=true&phone=5550100')))).toBe('/medicines?inStock=true');
    expect(canonicalHref(readRoute(url('/pharmacies?radius=03&location=private-address')))).toBe('/pharmacies');
    expect(canonicalHref(readRoute(url('/medicines?query=&q=Napa')))).toBe('/medicines');
  });

  test('handles direct routes, nested unknown paths, trailing slash, and old medicine bookmarks', () => {
    for (const [path, page] of [['/', 'home'], ['/medicines/', 'medicines'], ['/pharmacies', 'pharmacies'], ['/ambulance', 'ambulance'], ['/blog', 'blog'], ['/login', 'login'], ['/unrecognized/path/', 'notFound']]) {
      expect(readRoute(url(path)).page).toBe(page);
    }
    expect(canonicalHref(readRoute(url('/find-medicine///?q=Paracetamol+500mg')))).toBe('/medicines?query=Paracetamol+500mg');
  });

  test('matches and generates encoded dynamic paths with safe public IDs', () => {
    const pattern = '/medicines/:id/sellers/:pharmacyId';
    const path = formatPath(pattern, { id: 'নাপা', pharmacyId: 'square-1' });
    expect(path).toContain('%');
    expect(matchPath(pattern, `${path}/`)).toEqual({ id: 'নাপা', pharmacyId: 'square-1' });
    expect(matchPath('/medicines/:id', '/medicines/napa%2Fprivate')).toBeNull();
    expect(matchPath('/medicines/:id', '/medicines/%E0%A4')).toBeNull();
    expect(matchPath('/medicines/:id', '/medicines')).toBeNull();
    expect(() => formatPath('/medicines/:id', { id: '../private' })).toThrow('Invalid public route identifier');
  });
});

describe('History API', () => {
  test('keeps direct entries and browser navigation inside the Pages project path', () => {
    const { browser } = browserAt('/MediSphere/find-medicine/?q=Napa');
    const router = createRouter(browser, '/MediSphere');
    router.connect();
    expect(browser.location.pathname + browser.location.search).toBe('/MediSphere/medicines/?query=Napa');
    expect(router.hrefFor({ page: 'home' })).toBe('/MediSphere/');
    router.navigate({ page: 'pharmacies', payload: { radius: 3 } });
    expect(browser.location.pathname + browser.location.search).toBe('/MediSphere/pharmacies/?radius=3');
    router.back();
    expect(router.getSnapshot().route.page).toBe('medicines');
  });

  test('initializes from a direct URL and reconstructs on refresh', () => {
    const { browser, counts } = browserAt('/pharmacies/?openNow=true&radius=3&location=Dhanmondi');
    const router = createRouter(browser);
    const disconnect = router.connect();
    expect(browser.location.pathname).toBe('/pharmacies');
    expect(counts().pushes).toBe(0);
    expect(createRouter(browser).getSnapshot().route).toEqual(router.getSnapshot().route);
    disconnect();
  });

  test('navigates, replaces, and restores payload and viewport on back and forward', () => {
    const { browser, counts } = browserAt('/');
    const router = createRouter(browser);
    const disconnect = router.connect();
    browser.scrollY = 310;
    router.navigate({ page: 'medicines', payload: { query: 'Napa' } });
    expect(router.getSnapshot().viewport).toEqual({ x: 0, y: 0 });
    expect(router.getSnapshot().focus).toBe(true);
    router.replace({ page: 'medicines', payload: { query: 'Napa', inStock: true } });
    expect(router.getSnapshot().viewport).toBeUndefined();
    browser.scrollY = 440;
    router.back();
    expect(router.getSnapshot().route.page).toBe('home');
    expect(router.getSnapshot().viewport).toEqual({ x: 0, y: 310 });
    router.forward();
    expect(router.getSnapshot().route.payload).toEqual({ query: 'Napa', location: undefined, inStock: true });
    expect(router.getSnapshot().viewport).toEqual({ x: 0, y: 440 });
    expect(counts().pushes).toBe(1);
    disconnect();
  });

  test('skips equivalent navigation without notifying subscribers', () => {
    const { browser, counts } = browserAt('/medicines?inStock=true&query=Paracetamol+500mg');
    const router = createRouter(browser);
    const disconnect = router.connect();
    let notifications = 0;
    const unsubscribe = router.subscribe(() => { notifications++; });
    router.navigate({ page: 'medicines', payload: { query: 'paracetamol 500 mg', inStock: true } });
    expect(counts().pushes).toBe(0);
    expect(notifications).toBe(0);
    unsubscribe();
    disconnect();
  });

  test('keeps free text out of URLs and history and clears it on traversal', () => {
    const { browser, counts } = browserAt('/');
    const router = createRouter(browser);
    const disconnect = router.connect();
    router.navigate({ page: 'medicines', payload: { query: 'private test text', location: 'Dhaka' } });
    expect(browser.location.href).toBe(`${origin}/medicines?location=Dhaka`);
    expect(Object.keys(browser.history.state as object)).toEqual(['medisphereEntry']);
    expect(router.getSnapshot().localQuery).toBe('private test text');
    router.navigate({ page: 'medicines', payload: { query: 'another private test', location: 'Dhaka' } });
    expect(counts().pushes).toBe(1);
    router.back();
    router.forward();
    expect(router.getSnapshot().localQuery).toBe('');
    expect(createRouter(browser).getSnapshot().localQuery).toBe('');
    disconnect();
  });

  test('cleans up listeners and browser scroll mode across Strict Mode lifecycles', () => {
    const { browser, counts } = browserAt('/');
    const router = createRouter(browser);
    router.connect()();
    const disconnect = router.connect();
    expect(counts().listeners).toBe(1);
    expect(browser.history.scrollRestoration).toBe('manual');
    disconnect();
    expect(counts().listeners).toBe(0);
    expect(browser.history.scrollRestoration).toBe('auto');
  });

  test('keeps a double-slash unknown path on the same origin', () => {
    const { browser } = browserAt(`${origin}//invalid/path?discard=this`);
    const router = createRouter(browser);
    router.connect()();
    expect(browser.location.href).toBe(`${origin}//invalid/path`);
    expect(router.getSnapshot().route.page).toBe('notFound');
  });
});

describe('homepage and links', () => {
  test('the homepage uses native service anchors and submits the typed medicine destination', () => {
    const { browser } = browserAt('/');
    const router = createRouter(browser);
    const page = renderToStaticMarkup(<RouterProvider router={router}><HomePage city="Dhaka" query="Napa" onQueryChange={() => {}}/></RouterProvider>);
    expect(page).toContain('id="medicine-search"');
    expect(page).not.toContain('Skip to search');
    expect(page).not.toContain('Explore services');
    expect(page).toContain('href="#services"');
    expect(page.match(/class="hero-line"/g)).toHaveLength(3);
    expect(page).toContain('All in One Place.');
    expect(page).toContain('Scroll to explore');
    expect(page).toContain('Upload Prescription');
    expect(page).toContain('Medicine Availability');
    expect(page).not.toContain('data-hero-beat');
    expect(page).toContain('href="/pharmacies"');
    expect(page).toContain('href="/ambulance"');
    expect(page).toContain('href="/medicines"');
    const chapters = [...page.matchAll(/aria-labelledby="showcase-(\w+)-title"/g)].map(([, id]) => id);
    expect(chapters).toEqual(['prescription', 'medicines', 'pharmacies', 'ambulance', 'blood']);
    expect(page).toContain('type="button">Upload Prescription');
    expect(page).toContain('Text recognition is not available.');
    router.navigate(medicineSearchTarget('Napa', 'Dhaka'));
    expect(browser.location.href).toBe(`${origin}/medicines?query=Napa&location=Dhaka`);
  });

  test('applies directory URL payloads to actual result cards', () => {
    function directory(path: string) {
      const { browser } = browserAt(path);
      const router = createRouter(browser);
      const { route } = router.getSnapshot();
      if (route.page !== 'medicines' && route.page !== 'pharmacies' && route.page !== 'ambulance') throw new Error('Expected a directory route');
      return renderToStaticMarkup(<RouterProvider router={router}><DirectoryRoute city="Dhaka" route={route} localQuery=""/></RouterProvider>);
    }
    expect(directory('/medicines?query=Napa&inStock=true')).toContain('Showing 1–1 of 1 sample medicines');
    expect(directory('/medicines?query=Napa&inStock=false')).toContain('No matching results');
    expect(directory('/pharmacies?location=Dhanmondi&radius=3&openNow=true')).toContain('Showing 1–2 of 2 sample pharmacies');
    expect(directory('/pharmacies?radius=1&openNow=true')).toContain('No matching results');
    expect(directory('/ambulance?availableNow=true')).toContain('Showing 1–6 of 7 sample ambulance providers');
  });

  test('renders usable hrefs, target attributes, and active navigation state', () => {
    const { browser } = browserAt('/medicines?query=Napa');
    const router = createRouter(browser);
    const page = renderToStaticMarkup(<RouterProvider router={router}>
      <Link to={{ page: 'medicines', payload: { query: 'Napa' } }} activeClassName="active" className="nav-link">Find Medicine</Link>
      <Link to={{ page: 'blog' }} target="_blank" markActive>Read</Link>
    </RouterProvider>);
    expect(page).toContain('href="/medicines?query=Napa" class="nav-link active" aria-current="page"');
    expect(page).toContain('target="_blank" href="/blog"');
    expect(page.match(/aria-current=/g)).toHaveLength(1);
  });

  test('intercepts only uncancelled, unmodified internal primary navigation', () => {
    const click = { button: 0, defaultPrevented: false, ctrlKey: false, metaKey: false, altKey: false, shiftKey: false };
    const link = { href: '/medicines', target: '', download: false, origin };
    expect(isPlainLinkClick(click, link)).toBe(true);
    for (const modifier of ['ctrlKey', 'metaKey', 'altKey', 'shiftKey', 'defaultPrevented'] as const) {
      expect(isPlainLinkClick({ ...click, [modifier]: true }, link)).toBe(false);
    }
    expect(isPlainLinkClick({ ...click, button: 1 }, link)).toBe(false);
    expect(isPlainLinkClick(click, { ...link, target: '_blank' })).toBe(false);
    expect(isPlainLinkClick(click, { ...link, download: true })).toBe(false);
    expect(isPlainLinkClick(click, { ...link, href: 'https://example.org/' })).toBe(false);
  });
});

describe('site footer', () => {
  function renderRoute(path: string) {
    const { browser } = browserAt(path);
    return renderToStaticMarkup(<App router={createRouter(browser)}/>);
  }

  function expectSiteFooter(markup: string) {
    expect(markup.match(/<footer\b/g)).toHaveLength(1);
    expect(markup).toContain('</main><footer class="site-footer">');
    const footer = markup.match(/<footer\b[\s\S]*?<\/footer>/)?.[0] ?? '';
    expect(footer).toContain('Target 3.8 — Universal Health Coverage');
    expect(footer).toContain('Healthcare Access <span>for Everyone.</span>');
    expect(footer).toContain('How MediSphere Aligns with SDG 3.8');
    expect(footer.match(/<li>/g)).toHaveLength(4);
    expect(footer.match(/<img\b/g)).toHaveLength(3);
    expect(footer).toContain('href="https://sdgs.un.org/goals/goal3"><span>Explore Sustainable Development Goal 3</span>');
    expect(footer).toContain('Healthcare platform · Frontend prototype');
    return footer;
  }

  const paths = [
    ...routeEntries.map(([, { path }]) => path),
    `${legacyMedicinePath}?q=Napa`,
    '/unknown/page',
    ...bloodViews.map(view => routeHref({ page: 'blood', payload: { view } })),
  ];

  for (const path of paths) {
    test(`renders one visible shell footer for ${path}`, () => {
      expectSiteFooter(renderRoute(path));
    });
  }

  test('renders the same footer in the static homepage at the Pages base path', () => {
    const markup = staticHome('/MediSphere', '/MediSphere/medisphere-logo.svg');
    expect(markup).toContain('href="/MediSphere/medicines/"');
    expect(expectSiteFooter(markup)).toBe(expectSiteFooter(renderRoute('/')));
  });

  test('uses the emitted artwork paths when provided by the static build', () => {
    const artwork = {
      goalIcon: '/MediSphere/sdg-goal-3-abc.png',
      wordmark: '/MediSphere/sdg-wordmark-def.png',
      illustration: '/MediSphere/universal-healthcare-illustration-ghi.webp',
    };
    const footer = expectSiteFooter(staticHome('/MediSphere', '/MediSphere/medisphere-logo.svg', artwork));
    for (const src of Object.values(artwork)) expect(footer).toContain(`src="${src}"`);
  });
});

test('server fallback accepts documents and leaves API, asset and non-page requests alone', () => {
  const page = (path: string, init: RequestInit = { headers: { accept: 'text/html' } }) => isPageRequest(new Request(url(path), init), url(path).pathname);
  expect(page('/unknown/deep/page')).toBe(true);
  expect(page('/unknown', { method: 'HEAD', headers: { 'sec-fetch-dest': 'document' } })).toBe(true);
  for (const path of ['/api/missing', '/%61pi/missing', '/image.webp', '/assets/missing', '/src/main.tsx']) expect(page(path)).toBe(false);
  expect(page('/unknown', { headers: { accept: 'application/json' } })).toBe(false);
  expect(page('/unknown', { headers: { accept: 'text/html', 'sec-fetch-dest': 'script' } })).toBe(false);
  expect(page('/unknown', { method: 'POST', headers: { accept: 'text/html' } })).toBe(false);
});
