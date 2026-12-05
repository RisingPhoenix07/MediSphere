import { lazy, Suspense, useContext, useLayoutEffect, useState, useSyncExternalStore } from 'react';
import type { ReactNode, Ref } from 'react';
import { AnimatePresence, useIsPresent } from 'motion/react';
import * as m from 'motion/react-m';
import DirectoryPreferencesProvider from './features/directory/DirectoryPreferences';
import DirectoryRoute from './features/directory/DirectoryRoute';
import MotionProvider, { MotionSettings } from './motion/MotionProvider';
import { tween } from './motion/tokens';
import HomePage from './features/home/HomePage';
import type { City } from './features/directory/public-locations';
import MainLayout from './layouts/MainLayout';
import { RouterProvider, useRouterStore } from './router/RouterProvider';
import type { RouterStore } from './router/history';
const BloodDonationPage = lazy(() => import('./features/blood/BloodDonationPage'));
const RouteMessage = lazy(() => import('./router/RouteMessage'));

function RouteScreen({ page, children, ref }: { page: string; children: ReactNode; ref?: Ref<HTMLDivElement> }) {
  const present = useIsPresent();
  const { reduced } = useContext(MotionSettings);
  const pharmacyEntrance = !reduced && page === 'pharmacies';
  const animated = pharmacyEntrance || (!reduced && (page === 'home' || page === 'medicines'));
  return <m.div ref={ref} className="route-screen" inert={!present}
    initial={pharmacyEntrance ? { opacity: .85, y: 6 } : false}
    animate={pharmacyEntrance ? { opacity: 1, y: 0 } : { opacity: 1 }}
    transition={pharmacyEntrance ? tween('standard') : undefined}
    exit={animated ? { opacity: 0, transition: tween('micro') } : undefined}>
    {children}
  </m.div>;
}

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
  } else if (route.page === 'blood') {
    content = <BloodDonationPage city={city} view={route.payload?.view ?? 'find'}/>;
  } else {
    content = <RouteMessage page={route.page}/>;
  }

  return <Suspense fallback={<p className="container route-loading" role="status">Loading page…</p>}>
    <AnimatePresence mode="popLayout" initial={route.page === 'pharmacies' || route.page === 'ambulance'}>
      <RouteScreen key={route.page} page={route.page}>{content}</RouteScreen>
    </AnimatePresence>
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
