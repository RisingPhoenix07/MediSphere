import { useEffect, useId, useRef, useState } from 'react';
import type { KeyboardEvent } from 'react';
import Icon from './Icon';
import { cities } from '../features/directory/public-locations';
import type { City } from '../features/directory/public-locations';
import { nearbySupportedCity } from '../features/directory/city-proximity';
import './location-selector.css';

function positionPopover(trigger: HTMLElement, panel: HTMLElement) {
  const anchor = trigger.getBoundingClientRect();
  const viewport = window.visualViewport;
  const edge = 12;
  const viewportLeft = viewport?.offsetLeft ?? 0;
  const viewportTop = viewport?.offsetTop ?? 0;
  const viewportWidth = Math.min(viewport?.width ?? Infinity, document.documentElement.clientWidth);
  const viewportHeight = viewport?.height ?? window.innerHeight;
  const viewportBottom = viewportTop + viewportHeight;
  const width = Math.min(312, viewportWidth - edge * 2);
  const left = Math.max(viewportLeft + edge, Math.min(anchor.right - width, viewportLeft + viewportWidth - width - edge));
  // Keep the search and first action reachable when a mobile keyboard shrinks the visual viewport.
  const top = Math.max(viewportTop + edge, Math.min(anchor.bottom + 8, viewportBottom - edge - 144));

  panel.style.setProperty('--location-width', `${width}px`);
  panel.style.setProperty('--location-left', `${left}px`);
  panel.style.setProperty('--location-top', `${top}px`);
  panel.style.setProperty('--location-max-height', `${Math.max(0, viewportBottom - top - edge)}px`);
}

export default function LocationSelector({ city, onCityChange }: { city: City; onCityChange: (city: City) => void }) {
  const id = useId();
  const trigger = useRef<HTMLButtonElement>(null);
  const panel = useRef<HTMLDivElement>(null);
  const search = useRef<HTMLInputElement>(null);
  const options = useRef(new Map<City, HTMLButtonElement>());
  const request = useRef(0);
  const [open, setOpen] = useState(false);
  const [query, setQuery] = useState('');
  const [focusedCity, setFocusedCity] = useState<City>(city);
  const [locating, setLocating] = useState(false);
  const [message, setMessage] = useState('');
  const results = cities.filter(option => option.toLowerCase().includes(query.trim().toLowerCase()));
  const activeCity = results.includes(focusedCity) ? focusedCity : results[0];

  useEffect(() => {
    if (!open || !trigger.current || !panel.current) return;
    const anchor = trigger.current;
    const popover = panel.current;
    const viewport = window.visualViewport;
    let frame = 0;
    const schedule = () => {
      if (frame) return;
      frame = requestAnimationFrame(() => {
        frame = 0;
        if (!popover.matches(':popover-open')) return;
        const bounds = anchor.getBoundingClientRect();
        if (bounds.bottom <= 0 || bounds.top >= window.innerHeight) popover.hidePopover();
        else positionPopover(anchor, popover);
      });
    };
    const observer = new ResizeObserver(schedule);
    const header = anchor.closest('header');
    if (header) observer.observe(header);
    observer.observe(anchor);
    window.addEventListener('resize', schedule);
    window.addEventListener('scroll', schedule, { passive: true });
    viewport?.addEventListener('resize', schedule);
    viewport?.addEventListener('scroll', schedule);
    return () => {
      cancelAnimationFrame(frame);
      observer.disconnect();
      window.removeEventListener('resize', schedule);
      window.removeEventListener('scroll', schedule);
      viewport?.removeEventListener('resize', schedule);
      viewport?.removeEventListener('scroll', schedule);
    };
  }, [open]);

  function closeAndFocus() {
    panel.current?.hidePopover();
    trigger.current?.focus({ preventScroll: true });
  }

  function selectCity(next: City) {
    closeAndFocus();
    if (next !== city) onCityChange(next);
  }

  function locate() {
    if (locating) return;
    if (!navigator.geolocation) {
      setMessage('Current location is unavailable here. Select a city below.');
      return;
    }

    const requestId = ++request.current;
    const stillOpen = () => request.current === requestId && panel.current?.matches(':popover-open');
    setLocating(true);
    setMessage('Finding your nearest city…');
    navigator.geolocation.getCurrentPosition(({ coords }) => {
      if (!stillOpen()) return;
      setLocating(false);
      const nearest = nearbySupportedCity(coords);
      if (nearest) selectCity(nearest);
      else setMessage('No supported city could be matched. Select a city below.');
    }, error => {
      if (!stillOpen()) return;
      setLocating(false);
      setMessage(error.code === 1
        ? 'Location permission was denied. Select a city below.'
        : 'Your location could not be determined. Try again or select a city below.');
    }, { timeout: 9000 });
  }

  function handleListKeys(event: KeyboardEvent<HTMLDivElement>) {
    if (!activeCity) return;
    const index = results.indexOf(activeCity);
    const next = {
      ArrowUp: results[Math.max(0, index - 1)],
      ArrowDown: results[Math.min(results.length - 1, index + 1)],
      Home: results[0],
      End: results.at(-1),
    }[event.key];
    if (!next) return;
    event.preventDefault();
    options.current.get(next)?.focus();
  }

  return <div className="location-selector" onBlur={event => {
    if (event.relatedTarget && !event.currentTarget.contains(event.relatedTarget)) panel.current?.hidePopover();
  }}>
    <button ref={trigger} className="location-trigger" type="button" popoverTarget={id}
      aria-haspopup="dialog" aria-controls={id} aria-expanded={open} aria-label={`Select city, current city ${city}`}>
      <Icon name="pin" size={20}/><span>{city}</span>
      <span className="location-chevron"><Icon name="chevron" size={14}/></span>
    </button>
    <div ref={panel} className="location-popover" id={id} popover="auto" role="dialog" aria-labelledby={`${id}-title`}
      onBeforeToggle={event => {
        if (event.newState === 'open' && trigger.current) positionPopover(trigger.current, event.currentTarget);
        else ++request.current;
      }}
      onToggle={event => {
        const showing = event.newState === 'open';
        setOpen(showing);
        if (showing) search.current?.focus({ preventScroll: true });
        else {
          setQuery('');
          setFocusedCity(city);
          setLocating(false);
          setMessage('');
        }
      }}
      onKeyDown={event => {
        if (event.key !== 'Escape') return;
        event.preventDefault();
        event.stopPropagation();
        closeAndFocus();
      }}>
      <h2 id={`${id}-title`}>Select your location</h2>
      <label className="location-search">
        <Icon name="search" size={17}/><span className="sr-only">Search cities</span>
        <input ref={search} type="search" placeholder="Search cities" autoComplete="off" value={query}
          onChange={event => setQuery(event.target.value)} onKeyDown={event => {
            if (!activeCity) return;
            if (event.key === 'ArrowDown' || event.key === 'ArrowUp') {
              event.preventDefault();
              options.current.get(event.key === 'ArrowDown' ? results[0] : results.at(-1) ?? activeCity)?.focus();
            } else if (event.key === 'Enter' && results.length === 1) {
              event.preventDefault();
              selectCity(activeCity);
            }
          }}/>
      </label>
      <button className="location-detect" type="button" onClick={locate} aria-disabled={locating}>
        <Icon name="navigate" size={17}/>Use my current location
      </button>
      <p className="location-status" role="status">{message}</p>
      {results.length > 0 ? <div className="location-cities" role="listbox" aria-label="Cities" onKeyDown={handleListKeys}>
        {results.map(option => <button key={option} role="option" type="button"
          ref={node => { if (node) options.current.set(option, node); else options.current.delete(option); }}
          aria-selected={option === city} tabIndex={option === activeCity ? 0 : -1}
          onFocus={() => setFocusedCity(option)} onClick={() => selectCity(option)}>
          <Icon name="pin" size={16}/><span>{option}</span>{option === city && <Icon name="check" size={16}/>}
        </button>)}
      </div> : <p className="location-empty" role="status">No cities match your search.</p>}
    </div>
  </div>;
}
