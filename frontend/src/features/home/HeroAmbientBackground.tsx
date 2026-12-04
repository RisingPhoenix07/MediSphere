import { useEffect, useId, useRef } from 'react';
import type { CSSProperties } from 'react';
import { helixPaths } from './hero-helix';
import './hero-ambient-background.css';

const capsules = ['upper-left', 'middle-left', 'lower-left', 'lower-right'] as const;

export default function HeroAmbientBackground({ enabled, paused }: { enabled: boolean; paused: boolean }) {
  const id = useId();
  const root = useRef<HTMLDivElement>(null);
  const dna = useRef<SVGSVGElement>(null);
  const started = useRef(false);

  useEffect(() => {
    const backdrop = root.current;
    const helix = dna.current;
    if (!enabled || !backdrop || !helix) return;
    const preference = window.matchMedia('(prefers-reduced-motion: reduce)');
    const bounds = backdrop.getBoundingClientRect();
    let inView = bounds.bottom > 0 && bounds.top < window.innerHeight;

    function update() {
      if (!backdrop || !helix) return;
      const suspended = paused || preference.matches || document.hidden || !inView;
      backdrop.toggleAttribute('data-suspended', suspended);
      if (suspended) helix.pauseAnimations();
      else {
        helix.unpauseAnimations();
        if (!started.current) {
          for (const animation of helix.querySelectorAll<SVGAnimateElement>('animate')) animation.beginElement();
          started.current = true;
        }
      }
    }

    const observer = typeof IntersectionObserver === 'undefined' ? undefined : new IntersectionObserver(([entry]) => {
      inView = entry.isIntersecting;
      update();
    });
    observer?.observe(backdrop);
    document.addEventListener('visibilitychange', update);
    preference.addEventListener('change', update);
    update();
    return () => {
      observer?.disconnect();
      document.removeEventListener('visibilitychange', update);
      preference.removeEventListener('change', update);
    };
  }, [enabled, paused]);

  return <div ref={root} className="hero-ambient" aria-hidden="true" data-motion-enabled={enabled || undefined} data-hero-beat="ambient-fade">
    <svg className="hero-ambient-defs" width="0" height="0" focusable="false">
      <defs>
        <linearGradient id={`${id}-capsule-white`} x2=".08" y2="1">
          <stop stopColor="#c0d4e9"/><stop offset=".24" stopColor="#fdfefe"/><stop offset=".5" stopColor="#edf6ff"/>
          <stop offset=".84" stopColor="#c9ddeb"/><stop offset="1" stopColor="#9bb7d1"/>
        </linearGradient>
        <linearGradient id={`${id}-capsule-blue`} x2=".08" y2="1">
          <stop stopColor="#4c82b1"/><stop offset=".24" stopColor="#a9d3ee"/><stop offset=".53" stopColor="#70addb"/>
          <stop offset=".85" stopColor="#538dbe"/><stop offset="1" stopColor="#376893"/>
        </linearGradient>
        <linearGradient id={`${id}-capsule-glint`}>
          <stop stopColor="#fff" stopOpacity="0"/><stop offset=".32" stopColor="#fff" stopOpacity=".78"/>
          <stop offset=".78" stopColor="#fff" stopOpacity=".32"/><stop offset="1" stopColor="#fff" stopOpacity="0"/>
        </linearGradient>
        <symbol id={`${id}-capsule`} viewBox="0 0 160 68">
          <path d="M75 8H35a26 26 0 0 0 0 52h40Z" fill={`url(#${id}-capsule-white)`}/>
          <path d="M75 8h50a26 26 0 0 1 0 52H75Z" fill={`url(#${id}-capsule-blue)`}/>
          <rect x="9.5" y="8.5" width="141" height="51" rx="25.5" fill="none" stroke="#42688a" strokeOpacity=".16"/>
          <path d="M75 9v50" stroke="#47799d" strokeOpacity=".25"/>
          <path d="M24 26c5-7 11-9 21-9h73c11 0 18 2 23 7-12-4-23-4-32-4H47c-9 0-15 3-23 6Z"
            fill={`url(#${id}-capsule-glint)`}/>
        </symbol>
      </defs>
    </svg>

    <svg ref={dna} className="hero-ambient-dna" viewBox="0 0 180 374" fill="none" focusable="false">
      <defs>
        <linearGradient id={`${id}-dna-ink`} x2=".9" y2="1">
          <stop stopColor="#558dbe"/><stop offset=".47" stopColor="#8bbce2"/><stop offset="1" stopColor="#679bc7"/>
        </linearGradient>
      </defs>
      {helixPaths.map(({ part, initial, phases }) => <path key={part} className={`hero-helix-${part}`}
        style={{ '--helix-ink': `url(#${id}-dna-ink)` } as CSSProperties} d={initial}>
        {enabled && <animate attributeName="d" values={phases} begin="indefinite" dur="23s" repeatCount="indefinite"/>}
      </path>)}
    </svg>

    {capsules.map(position => <svg className={`hero-capsule hero-capsule-${position}`} key={position}
      viewBox="0 0 160 68" focusable="false"><use href={`#${id}-capsule`}/></svg>)}
  </div>;
}
