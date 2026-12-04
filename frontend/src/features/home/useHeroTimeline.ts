import { useContext, useLayoutEffect, useRef } from 'react';
import { useIsPresent } from 'motion/react';
import { gsap } from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';
import { MotionSettings } from '../../motion/MotionProvider';

function buildTimeline(hero: HTMLElement) {
  const select = gsap.utils.selector(hero);
  const beat = (name: string) => select(`[data-hero-beat="${name}"]`);
  const timeline = gsap.timeline({ paused: true, defaults: { ease: 'power3.out' } });

  timeline
    .addLabel('quick-actions', .025)
    .addLabel('benefits', .57)
    .addLabel('feature-transition', .94);

  beat('action').forEach((action, index) => {
    const time = index * .145;
    timeline
      .fromTo(action, { y: 3, opacity: 0, pointerEvents: 'none' },
        { y: 0, opacity: 1, duration: .17 }, `quick-actions+=${time}`)
      .fromTo(action.querySelector('svg'), { y: 3, opacity: 0 }, { y: 0, opacity: 1, duration: .10 }, `quick-actions+=${time + .02}`)
      .fromTo(action.querySelector('span'), { y: 3, opacity: 0 }, { y: 0, opacity: 1, duration: .11 }, `quick-actions+=${time + .035}`)
      .set(action, { pointerEvents: 'auto' }, `quick-actions+=${time + .17}`);
  });

  timeline
    .fromTo(beat('benefit-icon'), { y: 4, opacity: 0 }, { y: 0, opacity: 1, duration: .10, stagger: .052 }, 'benefits')
    .fromTo(beat('benefit-copy'), { y: 3, opacity: 0 }, { y: 0, opacity: 1, duration: .105, stagger: .052 }, 'benefits+=.04')
    .fromTo(beat('benefit-rule'), { scaleY: 0 }, { scaleY: 1, duration: .10, stagger: .052 }, 'benefits+=.04')
    .fromTo(beat('ambient-fade'), { opacity: 1 }, { opacity: .25, duration: .14, ease: 'none' }, .86)
    .fromTo(beat('progress'), { scaleX: 0 }, { scaleX: .94, duration: .94, ease: 'none' }, 0)
    .to(beat('progress'), { scaleX: 1, duration: .06, ease: 'none' }, 'feature-transition');

  return timeline;
}

export default function useHeroTimeline(staticView: boolean) {
  const root = useRef<HTMLElement>(null);
  const present = useIsPresent();
  const { reduced } = useContext(MotionSettings);

  useLayoutEffect(() => {
    const hero = root.current;
    const stage = hero?.querySelector<HTMLElement>('.hero-stage');
    const content = hero?.querySelector<HTMLElement>('.hero-stage-inner');
    const header = document.querySelector<HTMLElement>('.home-header');
    if (!hero || !stage || !content || !header || staticView || !present) return;

    const main = hero.closest('main');
    const wide = window.matchMedia('(min-width: 960px)');
    let available = 0;
    let headerHeight = 0;
    let viewportWidth = 0;
    let scene: gsap.Context | undefined;
    let mode: string | undefined;
    let frame = 0;

    function syncLayout() {
      if (!stage || !hero || !content || !header) return;
      const nextHeaderHeight = Math.ceil(header.getBoundingClientRect().height);
      const nextAvailable = document.documentElement.clientHeight - nextHeaderHeight;
      const nextWidth = document.documentElement.clientWidth;
      const resized = headerHeight !== nextHeaderHeight || available !== nextAvailable || viewportWidth !== nextWidth;
      headerHeight = nextHeaderHeight;
      available = nextAvailable;
      viewportWidth = nextWidth;
      main?.style.setProperty('--home-header-height', `${headerHeight}px`);

      if (reduced) return;

      const pinned = wide.matches && content.offsetHeight + 2 <= available;
      const nextMode = pinned ? 'pinned' : 'flow';
      if (pinned) hero.style.setProperty('--hero-stage-height', `${available}px`);
      else hero.style.removeProperty('--hero-stage-height');

      if (mode === nextMode) {
        if (resized) ScrollTrigger.refresh();
        return;
      }

      scene?.revert();
      gsap.registerPlugin(ScrollTrigger);
      mode = nextMode;
      hero.dataset.heroMotion = nextMode;
      scene = gsap.context(() => {
        ScrollTrigger.create({
          trigger: hero,
          pin: pinned ? stage : false,
          pinSpacing: pinned,
          start: () => `top ${headerHeight}px`,
          end: () => {
            const distance = pinned
              ? gsap.utils.clamp(200, 340, available * .42)
              : gsap.utils.clamp(115, 245, available * .34);
            return `+=${Math.round(distance)}`;
          },
          animation: buildTimeline(hero),
          scrub: true,
        });
      }, hero);
    }

    function scheduleLayout() {
      cancelAnimationFrame(frame);
      frame = requestAnimationFrame(syncLayout);
    }

    syncLayout();
    const observer = new ResizeObserver(scheduleLayout);
    observer.observe(header);
    observer.observe(content);
    window.addEventListener('resize', scheduleLayout);
    return () => {
      observer.disconnect();
      window.removeEventListener('resize', scheduleLayout);
      cancelAnimationFrame(frame);
      scene?.revert();
      delete hero.dataset.heroMotion;
      hero.style.removeProperty('--hero-stage-height');
      main?.style.removeProperty('--home-header-height');
    };
  }, [present, reduced, staticView]);

  function skipToSearch() {
    const input = root.current?.querySelector<HTMLInputElement>('#medicine-search');
    if (!input) return;
    const bounds = input.getBoundingClientRect();
    const headerBottom = document.querySelector('.home-header')?.getBoundingClientRect().bottom ?? 0;
    if (bounds.top < headerBottom || bounds.bottom > window.innerHeight) input.scrollIntoView({ block: 'center' });
    input.focus({ preventScroll: true });
  }

  return { root, skipToSearch };
}
