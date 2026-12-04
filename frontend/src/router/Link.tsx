import { useSyncExternalStore } from 'react';
import type { ComponentPropsWithoutRef, MouseEvent } from 'react';
import { useRouterStore } from './RouterProvider';
import { routeHref } from './url';
import type { NavigationTarget } from './router.types';

type LinkProps = Omit<ComponentPropsWithoutRef<'a'>, 'href' | 'aria-current'> & {
  to: NavigationTarget;
  activeClassName?: string;
  markActive?: boolean;
  onNavigate?: () => void;
};

export function isPlainLinkClick(event: Pick<MouseEvent, 'defaultPrevented' | 'button' | 'metaKey' | 'ctrlKey' | 'shiftKey' | 'altKey'>, link: {
  href: string; target: string; download: boolean; origin: string;
}) {
  return !event.defaultPrevented && event.button === 0 && !event.metaKey && !event.ctrlKey && !event.shiftKey && !event.altKey &&
    (!link.target || link.target.toLowerCase() === '_self') && !link.download && new URL(link.href, link.origin).origin === link.origin;
}

export default function Link({ to, activeClassName, markActive = false, onNavigate, onClick, className, ...props }: LinkProps) {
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
    router.navigate(to);
  }

  const classes = active && activeClassName ? [className, activeClassName].filter(Boolean).join(' ') : className;
  return <a {...props} href={routeHref(to)} className={classes} aria-current={active ? 'page' : undefined} onClick={follow}/>;
}
