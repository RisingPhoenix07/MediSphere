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
    .addLabel('eyebrow', 0)
    .addLabel('headline', .07)
    .addLabel('description', .30)
    .addLabel('search', .40)
    .addLabel('quick-actions', .58)
    .addLabel('benefits', .79)
    .addLabel('feature-transition', .94);

  timeline
    .fromTo(beat('eyebrow'), { y: 6, opacity: .88 }, { y: 0, opacity: 1, duration: .07 }, 'eyebrow')
    .fromTo(beat('eyebrow-line'), { scaleX: .15 }, { scaleX: 1, duration: .08 }, 'eyebrow')
    .fromTo(beat('heading-line'), { yPercent: 110 }, { yPercent: 0, duration: .13, stagger: .04 }, 'headline')
    .fromTo(beat('accent'), { y: 8, opacity: 0 }, { y: 0, opacity: 1, duration: .065 }, 'headline+=.16')
    .fromTo(beat('description'), { y: 9, opacity: 0 }, { y: 0, opacity: 1, duration: .085 }, 'description')
    .fromTo(beat('search-shell'), { y: 5, opacity: 0, pointerEvents: 'none' }, { y: 0, opacity: 1, duration: .16 }, 'search')
    .fromTo(beat('search-icon'), { x: -7, opacity: 0 }, { x: 0, opacity: 1, duration: .06 }, 'search+=.055')
    .fromTo(beat('search-input'), { opacity: 0 }, { opacity: 1, duration: .07 }, 'search+=.085')
    .fromTo(beat('search-button'), { x: -6, opacity: 0 }, { x: 0, opacity: 1, duration: .052 }, 'search+=.116')
    .set(beat('search-shell'), { pointerEvents: 'auto' }, 'search+=.17');

  beat('action').forEach((action, index) => {
    const time = index * .055;
    timeline
      .fromTo(action, { y: 3, opacity: 0, pointerEvents: 'none' },
        { y: 0, opacity: 1, duration: .085 }, `quick-actions+=${time}`)
      .fromTo(action.querySelector('svg'), { y: 3, opacity: 0 }, { y: 0, opacity: 1, duration: .045 }, `quick-actions+=${time + .02}`)
      .fromTo(action.querySelector('span'), { y: 3, opacity: 0 }, { y: 0, opacity: 1, duration: .05 }, `quick-actions+=${time + .035}`)
      .set(action, { pointerEvents: 'auto' }, `quick-actions+=${time + .085}`);
  });

  timeline
    .fromTo(beat('benefit-icon'), { y: 4, opacity: 0 }, { y: 0, opacity: 1, duration: .035, stagger: .016 }, 'benefits')
    .fromTo(beat('benefit-copy'), { y: 3, opacity: 0 }, { y: 0, opacity: 1, duration: .04, stagger: .016 }, 'benefits+=.012')
    .fromTo(beat('benefit-rule'), { scaleY: 0 }, { scaleY: 1, duration: .035, stagger: .016 }, 'benefits+=.012')
    .fromTo(beat('progress'), { scaleX: 0 }, { scaleX: .94, duration: .94, ease: 'none' }, 0)
    .to(beat('progress'), { scaleX: 1, duration: .06, ease: 'none' }, 'feature-transition');

  return timeline;
}

export default function useHeroTimeline(staticView: boolean) {
  const root = useRef<HTMLElement>(null);
  const master = useRef<gsap.core.Timeline | null>(null);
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

      if (reduced || !wide.matches || content.offsetHeight + 2 > available) {
        scene?.revert();
        scene = undefined;
        master.current = null;
        delete hero.dataset.heroMotion;
        hero.style.removeProperty('--hero-stage-height');
        return;
      }

      hero.style.setProperty('--hero-stage-height', `${available}px`);
      if (scene) {
        if (resized) ScrollTrigger.refresh();
        return;
      }

      gsap.registerPlugin(ScrollTrigger);
      hero.dataset.heroMotion = 'pinned';
      scene = gsap.context(() => {
        const timeline = buildTimeline(hero);
        master.current = timeline;
        ScrollTrigger.create({
          trigger: hero,
          pin: stage,
          pinSpacing: true,
          start: () => `top ${headerHeight}px`,
          end: () => `+=${Math.round(gsap.utils.clamp(300, 620, available * .68))}`,
          animation: timeline,
          // The playhead must finish at the pin end even after a fast scroll.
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
      master.current = null;
      delete hero.dataset.heroMotion;
      hero.style.removeProperty('--hero-stage-height');
      main?.style.removeProperty('--home-header-height');
    };
  }, [present, reduced, staticView]);

  function skipToSearch() {
    const input = root.current?.querySelector<HTMLInputElement>('#medicine-search');
    const timeline = master.current;
    const trigger = timeline?.scrollTrigger;
    if (timeline && trigger) {
      const searchReady = timeline.labels['quick-actions'] / timeline.duration();
      window.scrollTo({ top: trigger.start + (trigger.end - trigger.start) * searchReady, behavior: 'instant' });
      ScrollTrigger.update();
    }
    if (input && !trigger) input.scrollIntoView({ block: 'center' });
    input?.focus({ preventScroll: true });
  }

  return { root, skipToSearch };
}
