import { createContext, useMemo, useSyncExternalStore } from 'react';
import type { ReactNode } from 'react';
import { LazyMotion, MotionConfig } from 'motion/react';
import { tween } from './tokens';

const loadFeatures = () => import('./features').then(module => module.default);

function preference() {
  return window.matchMedia('(prefers-reduced-motion: reduce)');
}

function subscribe(listener: () => void) {
  const media = preference();
  media.addEventListener('change', listener);
  return () => media.removeEventListener('change', listener);
}

export const MotionSettings = createContext({
  reduced: false,
});

export default function MotionProvider({ children }: { children: ReactNode }) {
  const reduced = useSyncExternalStore(subscribe, () => preference().matches, () => false);
  const settings = useMemo(() => ({ reduced }), [reduced]);
  return <MotionSettings.Provider value={settings}>
    <MotionConfig reducedMotion={reduced ? 'always' : 'never'} transition={reduced ? { duration: 0 } : tween('standard')}>
      <LazyMotion features={loadFeatures} strict>{children}</LazyMotion>
    </MotionConfig>
  </MotionSettings.Provider>;
}
