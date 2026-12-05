import { gsap } from 'gsap';
import { ScrollTrigger } from 'gsap/ScrollTrigger';

export function bindShowcaseScroll(target: HTMLElement, pinned: boolean, update: (progress: number) => void) {
  gsap.registerPlugin(ScrollTrigger);
  const playhead = { progress: 0 };
  const timeline = gsap.timeline({
    scrollTrigger: {
      trigger: target,
      start: pinned ? 'top 80%' : 'top 95%',
      end: pinned ? 'bottom bottom' : 'bottom 92%',
      scrub: true,
    },
  });
  timeline.to(playhead, { progress: 1, duration: 1, ease: 'none', onUpdate: () => update(playhead.progress) });
  return () => {
    timeline.scrollTrigger?.kill();
    timeline.kill();
  };
}
