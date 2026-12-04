import { useContext } from 'react';
import type { HTMLMotionProps } from 'motion/react';
import * as m from 'motion/react-m';
import { MotionSettings } from './MotionProvider';
import { tween } from './tokens';

export function HeroArtwork({ className, image, immediate = false }: {
  className: string; image: string; immediate?: boolean;
}) {
  const { reduced } = useContext(MotionSettings);
  return <m.div layout={reduced || immediate ? false : true}
    layoutId={reduced || immediate ? undefined : "route-hero-art"} transition={tween('shared')} className={className} aria-hidden="true" style={{ backgroundImage: `url("${image}")` }}/>;
}

export function HeroHeading({ immediate, ...props }: HTMLMotionProps<'h1'> & { immediate?: boolean }) {
  const { reduced } = useContext(MotionSettings);
  return <m.h1 {...props} className={[props.className, !props.variants && !reduced && !immediate && 'hero-heading-enter'].filter(Boolean).join(' ')}/>;
}

export function HeroSearch({ immediate, ...props }: HTMLMotionProps<'form'> & { immediate?: boolean }) {
  const { reduced } = useContext(MotionSettings);
  return <m.form {...props} layout={reduced || immediate ? false : 'position'}
    layoutId={reduced || immediate ? undefined : 'route-hero-search'} transition={tween('shared')}/>;
}
