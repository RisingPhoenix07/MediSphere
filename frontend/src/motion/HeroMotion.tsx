import { useContext } from 'react';
import type { HTMLMotionProps } from 'motion/react';
import * as m from 'motion/react-m';
import { MotionSettings } from './MotionProvider';
import { accentEntrance, tween } from './tokens';

export function HeroArtwork({ className, image, standalone = false }: {
  className: string; image: string; standalone?: boolean;
}) {
  const { reduced } = useContext(MotionSettings);
  const shared = !reduced && !standalone;
  return <m.div layout={shared}
    {...(!reduced && standalone ? accentEntrance : {})}
    layoutId={shared ? 'route-hero-art' : undefined}
    transition={tween(standalone ? 'standard' : 'shared')}
    className={className} aria-hidden="true" style={{ backgroundImage: `url("${image}")` }}/>;
}

export function HeroHeading({ immediate, ...props }: HTMLMotionProps<'h1'> & { immediate?: boolean }) {
  const { reduced } = useContext(MotionSettings);
  return <m.h1 {...props} className={[props.className, !props.variants && !reduced && !immediate && 'hero-heading-enter'].filter(Boolean).join(' ')}/>;
}

export function HeroSearch({ immediate, ...props }: HTMLMotionProps<'form'> & { immediate?: boolean }) {
  const { reduced } = useContext(MotionSettings);
  return <m.form {...props} layout={immediate ? false : 'position'}
    layoutId={immediate ? undefined : 'route-hero-search'} transition={reduced ? { duration: 0 } : tween('shared')}/>;
}
