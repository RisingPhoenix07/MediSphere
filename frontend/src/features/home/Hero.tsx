import type { FormEvent, ReactNode } from 'react';
import { useContext, useLayoutEffect, useRef } from 'react';
import { useIsPresent } from 'motion/react';
import { HeroHeading, HeroSearch } from '../../motion/HeroMotion';
import { MotionSettings } from '../../motion/MotionProvider';
import Icon from '../../components/Icon';
import MedicineSearchInput from '../directory/MedicineSearchInput';
import Link from '../../router/Link';
import { routeHref } from '../../router/url';
import BenefitStrip from './BenefitStrip';
import HeroAmbientBackground from './HeroAmbientBackground';
import './hero.css';

type HeroProps = {
  query: string;
  onQueryChange: (value: string) => void;
  onSearch: (value: string) => void;
  onPrescription: () => void;
  staticBasePath?: string;
  ambientPaused?: boolean;
  onToggleAmbient?: () => void;
};

function Line({ children }: { children: ReactNode }) {
  return <span className="hero-line">{children}</span>;
}

export default function Hero({ query, onQueryChange, onSearch, onPrescription, staticBasePath, ambientPaused = false, onToggleAmbient }: HeroProps) {
  const staticView = staticBasePath !== undefined;
  const root = useRef<HTMLElement>(null);
  const present = useIsPresent();
  const { reduced } = useContext(MotionSettings);
  const motionAction = ambientPaused ? 'Resume background motion' : 'Pause background motion';
  const inputPlaceholder = 'Search for a medicine (e.g. Paracetamol 500mg)';

  useLayoutEffect(() => {
    const main = root.current?.closest('main');
    const header = document.querySelector<HTMLElement>('.home-header');
    if (staticView || !present || !main || !header) return;

    function syncHeaderHeight() {
      main?.style.setProperty('--home-header-height', `${header?.offsetHeight ?? 0}px`);
    }
    syncHeaderHeight();
    const observer = new ResizeObserver(syncHeaderHeight);
    observer.observe(header);
    return () => {
      observer.disconnect();
      main.style.removeProperty('--home-header-height');
    };
  }, [present, staticView]);

  function skipToSearch() {
    const input = root.current?.querySelector<HTMLInputElement>('#medicine-search');
    if (!input) return;
    const bounds = input.getBoundingClientRect();
    const headerBottom = document.querySelector('.home-header')?.getBoundingClientRect().bottom ?? 0;
    if (bounds.top < headerBottom || bounds.bottom > window.innerHeight) input.scrollIntoView({ block: 'center' });
    input.focus({ preventScroll: true });
  }

  function search(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (query.trim()) onSearch(query.trim());
  }

  function serviceLink(page: 'pharmacies' | 'ambulance', children: ReactNode) {
    return staticView
      ? <a href={staticBasePath + routeHref({ page }) + '/'}>{children}</a>
      : <Link to={{ page }}>{children}</Link>;
  }

  return <section ref={root} className="hero home-hero" aria-labelledby="hero-title">
    <div className="hero-stage">
      <HeroAmbientBackground enabled={!staticView} paused={ambientPaused}/>
      <div className="container hero-stage-inner">
        {!staticView && <div className="hero-stage-tools">
          <a className="hero-explore-cue" href="#services">
            <span className="hero-explore-line" aria-hidden="true"/>
            Scroll to explore <b aria-hidden="true">↓</b>
          </a>
          <button type="button" onClick={skipToSearch}>Skip to search</button>
          <a href="#services">Explore services <span aria-hidden="true">↓</span></a>
          {serviceLink('ambulance', <><Icon name="ambulance" size={16}/> Ambulance</>)}
          {!reduced && <button className="hero-ambient-toggle" type="button" aria-label={motionAction} title={motionAction}
            onClick={onToggleAmbient}>
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
              <path d={ambientPaused ? 'M9 5v14l11-7Z' : 'M9 5v14m6-14v14'}/>
            </svg>
            <span>{ambientPaused ? 'Resume motion' : 'Pause motion'}</span>
          </button>}
        </div>}
        <div className="hero-copy">
          <p className="eyebrow"><span className="hero-eyebrow-text">Your local healthcare partner</span><i aria-hidden="true"/></p>
          <HeroHeading className="home-hero-title" id="hero-title" immediate>
            <Line><span className="hero-title-lead">Find Medicines</span>, Nearby{' '}</Line>
            <Line>Pharmacies &amp; Ambulance{' '}</Line>
            <Line>Services — <span className="hero-title-accent">All in One Place.</span></Line>
          </HeroHeading>
          <p className="hero-description">Search medicines, compare prices, locate nearby pharmacies, or find ambulance services when you need them.</p>
          <div className="hero-search-layer">
            {staticView ? <div className="search-form">
              <Icon name="search" size={25}/><input aria-label="Search for a medicine" placeholder={inputPlaceholder} disabled/>
              <a className="button primary" href={staticBasePath + routeHref({ page: 'medicines' }) + '/'}>Search</a>
            </div> : <HeroSearch className="search-form" role="search" onSubmit={search}>
              <span className="hero-search-icon"><Icon name="search" size={25}/></span>
              <label htmlFor="medicine-search" className="sr-only">Search for a medicine</label>
              <MedicineSearchInput id="medicine-search" placeholder={inputPlaceholder} value={query} onValueChange={onQueryChange} required maxLength={100}/>
              <button className="button primary" type="submit">Search</button>
            </HeroSearch>}
          </div>
          <div className="quick-actions">
            <button type="button" disabled={staticView} onClick={onPrescription}><Icon name="camera" size={22}/><span>Upload Prescription</span></button>
            {serviceLink('pharmacies', <><Icon name="pin" size={22}/><span>Nearby Pharmacies</span></>)}
            {serviceLink('ambulance', <><Icon name="ambulance" size={23}/><span>Find Ambulance</span></>)}
          </div>
          {staticView && <p className="hero-static-note">Enable JavaScript for medicine search and prescription preview.</p>}
        </div>
        <BenefitStrip/>
      </div>
    </div>
  </section>;
}
