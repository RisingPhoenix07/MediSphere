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

export const reveal: Variants = {
  hidden: { opacity: .85, y: 8 },
  visible: { opacity: 1, y: 0, transition: tween('standard') },
};

export const medicineHeroItem: Variants = {
  hidden: { opacity: 0, y: 8 },
  visible: { opacity: 1, y: 0, transition: tween('standard') },
};

export const medicineHeroSequence: Variants = {
  hidden: {},
  visible: { transition: { staggerChildren: 0.04 } },
};
