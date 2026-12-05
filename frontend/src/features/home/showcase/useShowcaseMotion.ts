import { useContext, useLayoutEffect, useRef } from 'react';
import { inView, scroll } from 'motion/react';
import { MotionSettings } from '../../../motion/MotionProvider';
import { ease } from '../../../motion/tokens';

type Beat = readonly [start: number, end: number, from: Keyframe, to: Keyframe, ...rest: Keyframe[]];
export type Timeline = Record<string, Beat>;

const editorialEase = `cubic-bezier(${ease.join(',')})`;
const pinQuery = '(min-width: 760px) and (min-height: 600px)';

export function appear(start: number, end: number, transform = 'translateY(12px)'): Beat {
  return [start, end, { opacity: 0, transform }, { opacity: 1, transform: 'none' }];
}

export function draw(start: number, end: number): Beat {
  return [start, end, { strokeDashoffset: 1 }, { strokeDashoffset: 0 }];
}

const shared: Timeline = {
  index: appear(0, .09, 'translateY(6px)'),
  'title-one': appear(.015, .12, 'translateY(100%)'),
  'title-two': appear(.045, .155, 'translateY(100%)'),
  'title-three': appear(.075, .19, 'translateY(100%)'),
  description: appear(.09, .23),
  'cta-emphasis': [.89, 1, { boxShadow: '0 0 0 0 var(--scene-rule)' }, { boxShadow: '0 0 0 4px var(--scene-rule)' }],
  'cta-arrow': [.87, 1, { transform: 'translateX(0)' }, { transform: 'translateX(4px)' }],
  progress: [0, 1, { transform: 'scaleX(0)' }, { transform: 'scaleX(1)' }],
  'stage-exit': [.955, 1, { opacity: 1 }, { opacity: .83 }],
};

export function useShowcaseMotion(timeline: Timeline, gsapScrub = false) {
  const section = useRef<HTMLElement>(null);
  const { reduced } = useContext(MotionSettings);

  useLayoutEffect(() => {
    const target = section.current;
    if (!target || reduced || typeof target.animate !== 'function') return;

    const media = window.matchMedia(pinQuery);
    const beats = { ...shared, ...timeline };
    let stop = () => {};

    function setup() {
      stop();
      if (!target) return;

      const pinned = media.matches;
      if (pinned) target.dataset.pinned = '';
      const tracks = Array.from(target.querySelectorAll<HTMLElement | SVGElement>('[data-beat]'), element => {
        const key = element.getAttribute('data-beat') ?? '';
        const [start, end, from, ...frames] = beats[key];
        // Keep copy and controls stable in the touch layout. Scrub only the visual.
        if (!pinned && element.closest('.showcase-copy')) return null;
        const effect = element.animate(
          [{ ...from, easing: key === 'progress' || key === 'scan' ? 'linear' : editorialEase }, ...frames],
          { duration: 1000, fill: 'both' },
        );
        effect.pause();
        effect.currentTime = 0;
        return { start, end, effect, previous: 0 };
      });

      function update(progress: number) {
        for (const track of tracks) {
          if (!track) continue;
          const time = 1000 * Math.min(1, Math.max(0, (progress - track.start) / (track.end - track.start)));
          if (time === track.previous) continue;
          track.effect.currentTime = time;
          track.previous = time;
        }
      }
      const trigger = pinned ? target : target.querySelector<HTMLElement>('.showcase-visual') ?? target;
      let unsubscribe = scroll(update, {
        target: trigger,
        offset: pinned ? ['start 80%', 'end end'] : ['start 95%', 'end 92%'],
      });

      let disposed = false;
      const observe = gsapScrub ? inView(target, () => {
        void import('./scrub-scroll').then(({ bindShowcaseScroll }) => {
          if (disposed) return;
          const stopScrub = bindShowcaseScroll(trigger, pinned, update);
          unsubscribe();
          unsubscribe = stopScrub;
        }).catch(() => { /* The existing Motion schedule remains the fallback. */ });
      }, { margin: '75% 0px' }) : undefined;

      stop = () => {
        disposed = true;
        observe?.();
        unsubscribe();
        for (const track of tracks) track?.effect.cancel();
        delete target.dataset.pinned;
      };
    }

    setup();
    media.addEventListener('change', setup);
    return () => {
      media.removeEventListener('change', setup);
      stop();
    };
  }, [reduced, timeline, gsapScrub]);

  return section;
}
