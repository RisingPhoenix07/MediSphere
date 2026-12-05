import { useSyncExternalStore } from 'react';
import type { ComponentPropsWithoutRef, MouseEvent } from 'react';
import { useRouterStore } from './RouterProvider';
import type { NavigationTarget } from './router.types';

type LinkProps = Omit<ComponentPropsWithoutRef<'a'>, 'href'> & {
  to: NavigationTarget;
  activeClassName?: string;
  markActive?: boolean;
  onNavigate?: () => void;
  scroll?: boolean;
};

export function isPlainLinkClick(event: Pick<MouseEvent, 'defaultPrevented' | 'button' | 'metaKey' | 'ctrlKey' | 'shiftKey' | 'altKey'>, link: {
  href: string; target: string; download: boolean; origin: string;
}) {
  return !event.defaultPrevented && event.button === 0 && !event.metaKey && !event.ctrlKey && !event.shiftKey && !event.altKey &&
    (!link.target || link.target.toLowerCase() === '_self') && !link.download && new URL(link.href, link.origin).origin === link.origin;
}

export default function Link({ to, activeClassName, markActive = false, onNavigate, onClick, className, scroll, 'aria-current': ariaCurrent, ...props }: LinkProps) {
  const router = useRouterStore();
  const getActive = () => (markActive || Boolean(activeClassName)) && router.getSnapshot().route.page === to.page;
  const active = useSyncExternalStore(router.subscribe, getActive, getActive);

  function follow(event: MouseEvent<HTMLAnchorElement>) {
    onClick?.(event);
    const anchor = event.currentTarget;
    if (!isPlainLinkClick(event, {
      href: anchor.href, target: anchor.target, download: anchor.hasAttribute('download'), origin: window.location.origin,
    })) return;
    event.preventDefault();
    onNavigate?.();
    if (scroll === undefined) router.navigate(to);
    else router.navigate(to, { scroll });
  }

  const classes = active && activeClassName ? [className, activeClassName].filter(Boolean).join(' ') : className;
  return <a {...props} href={router.hrefFor(to)} className={classes} aria-current={ariaCurrent ?? (active ? 'page' : undefined)} onClick={follow}/>;
}
