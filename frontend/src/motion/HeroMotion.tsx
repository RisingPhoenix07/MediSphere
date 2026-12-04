import { useContext, useLayoutEffect, useRef } from 'react';
import type { ComponentPropsWithoutRef } from 'react';
import type { HTMLMotionProps } from 'motion/react';
import * as m from 'motion/react-m';
import { MotionSettings } from './MotionProvider';
import { tween } from './tokens';

export function HeroArtwork({ className, image, immediate = false }: {
  className: string; image: string; immediate?: boolean;
}) {
  const { reduced, artwork } = useContext(MotionSettings);
  const previous = useRef(artwork.current).current;
  useLayoutEffect(() => {
    artwork.current = immediate ? null : image;
    return () => { artwork.current = null; };
  }, [artwork, image, immediate]);

  return <m.div layout={reduced || immediate ? false : true}
    layoutId={reduced || immediate ? undefined : "route-hero-art"} transition={tween('shared')} className={className} aria-hidden="true" style={{ backgroundImage: `url("${image}")` }}>
    {previous && previous !== image && !reduced && !immediate &&
      <div className="hero-art-outgoing" style={{ backgroundImage: `url("${previous}")` }}/>}
  </m.div>;
}

export function HeroHeading({ immediate, ...props }: ComponentPropsWithoutRef<'h1'> & { immediate?: boolean }) {
  const { reduced } = useContext(MotionSettings);
  return <h1 {...props} className={[props.className, !reduced && !immediate && 'hero-heading-enter'].filter(Boolean).join(' ')}/>;
}

export function HeroSearch({ immediate, ...props }: HTMLMotionProps<'form'> & { immediate?: boolean }) {
  const { reduced } = useContext(MotionSettings);
  return <m.form {...props} layout={reduced || immediate ? false : 'position'}
    layoutId={reduced || immediate ? undefined : 'route-hero-search'} transition={tween('shared')}/>;
}
