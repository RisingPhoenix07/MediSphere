import type { Transition, Variants } from 'motion/react';

export const duration = {
  instant: 0.08,
  micro: 0.15,
  standard: 0.2,
  layout: 0.3,
  shared: 0.35,
} as const;

export const ease = [0.22, 1, 0.36, 1] as const;

export function tween(time: keyof typeof duration): Transition {
  return { type: 'tween', duration: duration[time], ease };
}

export const directoryHeroItem: Variants = {
  hidden: { opacity: 0, y: 8 },
  visible: { opacity: 1, y: 0, transition: tween('standard') },
};

export const directoryHeroSequence: Variants = {
  hidden: {},
  visible: { transition: { staggerChildren: 0.04 } },
};

// The shared search form gets its position from layout projection.
export const directorySearchReveal: Variants = {
  hidden: { opacity: .65 },
  visible: { opacity: 1, transition: tween('standard') },
};

export const listingStagger = .035;
export const buttonPress = { scale: .97, transition: tween('instant') };

export const accentEntrance = {
  initial: { opacity: .7, y: 4 },
  animate: { opacity: 1, y: 0 },
};

export const serviceEntrance = {
  initial: { opacity: .8, y: 6 },
  animate: { opacity: 1, y: 0 },
  transition: tween('shared'),
};

export const servicePanel = {
  initial: { opacity: .8, y: 5 },
  animate: { opacity: 1, y: 0 },
  exit: { opacity: 0, y: -3 },
  transition: tween('micro'),
};
