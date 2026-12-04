import { lazy, Suspense, useLayoutEffect, useState, useSyncExternalStore } from 'react';
import DirectoryPreferencesProvider from './features/directory/DirectoryPreferences';
import DirectoryRoute from './features/directory/DirectoryRoute';
import MotionProvider from './motion/MotionProvider';
import HomePage from './features/home/HomePage';
import type { City } from './features/directory/public-locations';
import MainLayout from './layouts/MainLayout';
import { RouterProvider, useRouterStore } from './router/RouterProvider';
import type { RouterStore } from './router/history';
const RouteMessage = lazy(() => import('./router/RouteMessage'));

function CommitNavigation({ snapshot }: { snapshot: ReturnType<RouterStore['getSnapshot']> }) {
  useLayoutEffect(() => {
    if (snapshot.focus) document.getElementById('main')?.focus({ preventScroll: true });
    if (snapshot.viewport) window.scrollTo(snapshot.viewport.x, snapshot.viewport.y);
  }, [snapshot]);
  return null;
}

function Outlet({ city }: { city: City }) {
  const router = useRouterStore();
  const snapshot = useSyncExternalStore(router.subscribe, router.getSnapshot, router.getSnapshot);
  const { route } = snapshot;
  const [homeQuery, setHomeQuery] = useState('');
  const title = router.getTitle();

  useLayoutEffect(() => { document.title = `MediSphere | ${title}`; }, [title]);

  let content;
  if (route.page === 'home') {
    content = <HomePage city={city} query={homeQuery} onQueryChange={setHomeQuery}/>;
  } else if (route.page === 'medicines' || route.page === 'pharmacies' || route.page === 'ambulance') {
    content = <DirectoryRoute key={route.page} city={city} route={route} localQuery={snapshot.localQuery}/>;
  } else {
    content = <RouteMessage page={route.page}/>;
  }

  return <Suspense fallback={<p className="container route-loading" role="status">Loading page…</p>}>
    {content}
    <CommitNavigation snapshot={snapshot}/>
  </Suspense>;
}

export default function App({ router }: { router: RouterStore }) {
  return <RouterProvider router={router}>
    <MotionProvider>
      <DirectoryPreferencesProvider><MainLayout>{city => <Outlet city={city}/>}</MainLayout></DirectoryPreferencesProvider>
    </MotionProvider>
  </RouterProvider>;
}
