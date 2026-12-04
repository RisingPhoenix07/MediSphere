import { createContext, useContext, useEffect, useSyncExternalStore } from 'react';
import type { ReactNode } from 'react';
import type { RouterStore } from './history';

const RouterContext = createContext<RouterStore | null>(null);

export function RouterProvider({ router, children }: { router: RouterStore; children: ReactNode }) {
  useEffect(() => router.connect(), [router]);
  return <RouterContext.Provider value={router}>{children}</RouterContext.Provider>;
}

export function useRouterStore() {
  const router = useContext(RouterContext);
  if (!router) throw new Error('RouterProvider is required');
  return router;
}

export function useRouter() {
  const router = useRouterStore();
  const snapshot = useSyncExternalStore(router.subscribe, router.getSnapshot, router.getSnapshot);
  const { route, localQuery } = snapshot;
  return { route, payload: route.payload, localQuery, navigate: router.navigate, replace: router.replace, back: router.back, forward: router.forward };
}

export function useCurrentPage() {
  const router = useRouterStore();
  const getPage = () => router.getSnapshot().route.page;
  return useSyncExternalStore(router.subscribe, getPage, getPage);
}
