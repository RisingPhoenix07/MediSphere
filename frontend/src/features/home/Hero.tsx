import type { FormEvent, ReactNode } from 'react';
import { useContext, useState } from 'react';
import { HeroHeading, HeroSearch } from '../../motion/HeroMotion';
import { MotionSettings } from '../../motion/MotionProvider';
import Icon from '../../components/Icon';
import MedicineSearchInput from '../directory/MedicineSearchInput';
import Link from '../../router/Link';
import { routeHref } from '../../router/url';
import BenefitStrip from './BenefitStrip';
import HeroAmbientBackground from './HeroAmbientBackground';
import useHeroTimeline from './useHeroTimeline';
import './hero.css';

type HeroProps = {
  query: string;
  onQueryChange: (value: string) => void;
  onSearch: (value: string) => void;
  onPrescription: () => void;
  staticBasePath?: string;
};

function Line({ children }: { children: ReactNode }) {
  return <span className="hero-line">{children}</span>;
}

export default function Hero({ query, onQueryChange, onSearch, onPrescription, staticBasePath }: HeroProps) {
  const staticView = staticBasePath !== undefined;
  const { root, skipToSearch } = useHeroTimeline(staticView);
  const [ambientPaused, setAmbientPaused] = useState(false);
  const { reduced } = useContext(MotionSettings);
  const motionAction = ambientPaused ? 'Resume background motion' : 'Pause background motion';
  const inputPlaceholder = 'Search for a medicine (e.g. Paracetamol 500mg)';

  function search(event: FormEvent<HTMLFormElement>) {
    event.preventDefault();
    if (query.trim()) onSearch(query.trim());
  }

  function serviceLink(page: 'medicines' | 'pharmacies' | 'ambulance', children: ReactNode, action = false) {
    const props = { 'data-hero-beat': action ? 'action' : undefined };
    return staticView
      ? <a {...props} href={staticBasePath + routeHref({ page }) + '/'}>{children}</a>
      : <Link {...props} to={{ page }}>{children}</Link>;
  }

  return <section ref={root} className="hero home-hero" aria-labelledby="hero-title">
    <div className="hero-stage">
      <HeroAmbientBackground enabled={!staticView} paused={ambientPaused}/>
      <div className="container hero-stage-inner">
        {!staticView && <div className="hero-stage-tools">
          <div className="hero-stage-progress" aria-hidden="true">
            <span className="hero-progress-track"><i data-hero-beat="progress"/></span>
            <span>Scroll to explore <b>↓</b></span>
          </div>
          <button type="button" onClick={skipToSearch}>Skip to search</button>
          <a href="#services">Explore services <span aria-hidden="true">↓</span></a>
          {serviceLink('ambulance', <><Icon name="ambulance" size={16}/> Ambulance</>)}
          {!reduced && <button className="hero-ambient-toggle" type="button" aria-label={motionAction} title={motionAction}
            onClick={() => setAmbientPaused(paused => !paused)}>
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
            <button type="button" disabled={staticView} onClick={onPrescription} data-hero-beat="action"><Icon name="camera" size={22}/><span>Upload Prescription</span></button>
            {serviceLink('pharmacies', <><Icon name="pin" size={22}/><span>Nearby Pharmacies</span></>, true)}
            {serviceLink('ambulance', <><Icon name="ambulance" size={23}/><span>Find Ambulance</span></>, true)}
          </div>
          {staticView && <p className="hero-static-note">Enable JavaScript for medicine search and prescription preview.</p>}
        </div>
        <BenefitStrip/>
      </div>
    </div>
  </section>;
}
