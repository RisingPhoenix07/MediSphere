import { useEffect, useRef } from 'react';
import './hero-backdrop.css';

export default function HeroBackdrop() {
  const backdrop = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const element = backdrop.current;
    if (!element || typeof IntersectionObserver === 'undefined') return;
    const observer = new IntersectionObserver(([entry]) => {
      element.toggleAttribute('data-offscreen', !entry.isIntersecting);
    });
    observer.observe(element);
    return () => observer.disconnect();
  }, []);

  return <div ref={backdrop} className="hero-backdrop" aria-hidden="true">
    <svg className="hero-dna" viewBox="0 0 180 300" fill="none" focusable="false">
      <g stroke="currentColor" strokeLinecap="round" strokeLinejoin="round">
        <path strokeWidth="2.8" d="M38 7c0 53 103 45 103 94S38 145 38 193s103 43 103 100"/>
        <path strokeWidth="2.8" opacity=".75" d="M142 7c0 53-103 45-103 94s103 44 103 92-103 43-103 100"/>
        <path strokeWidth="1.5" opacity=".64" d="M42 25h96M54 42h72M74 57h33M59 76h63M44 93h92m-93 18h94m-83 19h72m-52 17h32m-48 19h64m-77 16h91m-94 18h95m-83 18h72m-54 17h36m-53 19h70m-83 19h96"/>
      </g>
    </svg>
    <svg className="hero-molecules" viewBox="0 0 180 170" fill="none" focusable="false">
      <g stroke="currentColor" strokeWidth="2">
        <path d="m47 28 29 17v33L47 95 18 78V45L47 28Zm29 17 28-17 29 17v33l-29 17-28-17m28 17v29l24 14m5-60 25 14M47 28V11m0 84v27L25 135"/>
        <path opacity=".5" d="M26 49v24l20 12m8-47 15 9m24 4 13-8 18 10m-9 28 10-6"/>
      </g>
      <g fill="currentColor"><circle cx="47" cy="11" r="4"/><circle cx="128" cy="138" r="5"/><circle cx="158" cy="92" r="4"/><circle cx="25" cy="135" r="3.5"/></g>
    </svg>
    <svg className="hero-ecg" viewBox="0 0 252 70" fill="none" focusable="false">
      <path stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" d="M1 42h61l14-9 12 9h17l13-34 13 53 11-19h28l10-11 12 11h59"/>
    </svg>
    <svg className="hero-medical-marks" viewBox="0 0 100 100" preserveAspectRatio="none" focusable="false">
      <path vectorEffect="non-scaling-stroke" fill="none" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" d="M13 49h2m-1-1.5v3m65-37h2m-1-1.5v3m8 66h2m-1-1.5v3"/>
      <g fill="currentColor"><circle cx="10" cy="27" r=".31"/><circle cx="20" cy="61" r=".23"/><circle cx="5" cy="58" r=".25"/><circle cx="79" cy="69" r=".24"/><circle cx="93" cy="46" r=".29"/><circle cx="89" cy="13" r=".22"/><circle cx="73" cy="88" r=".20"/></g>
    </svg>
  </div>;
}
