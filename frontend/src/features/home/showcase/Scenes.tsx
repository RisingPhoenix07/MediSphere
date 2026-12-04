import type { ReactNode } from 'react';
import Icon from '../../../components/Icon';
import carton from '../../../assets/showcase/medicine-carton.webp';
import blister from '../../../assets/showcase/medicine-blister.webp';
import bottle from '../../../assets/showcase/medicine-bottle.webp';
import storefront from '../../../assets/showcase/pharmacy-storefront.webp';
import storefrontSmall from '../../../assets/showcase/pharmacy-storefront-small.webp';
import vehicle from '../../../assets/showcase/ambulance.webp';
import { prescriptionEntries } from './prescriptionInk';

function Panel({ className, beat, children }: { className: string; beat: string; children: ReactNode }) {
  return <div className={`scene-panel ${className}`} data-beat={beat} aria-hidden="true">{children}</div>;
}

function Line({ beat, d, route = false }: { beat: string; d: string; route?: boolean }) {
  return <path className={route ? 'scene-route' : 'scene-line'} data-beat={beat} pathLength="1" d={d}/>;
}

function Dot({ beat, x, y, kind = 'anchor' }: {
  beat: string;
  x: number;
  y: number;
  kind?: 'anchor' | 'location' | 'pin';
}) {
  return <g className={`scene-dot scene-dot-${kind}`} data-beat={beat}>
    <circle cx={x} cy={y} r={kind === 'anchor' ? 7 : 13}/>
    <circle cx={x} cy={y} r={kind === 'anchor' ? 2.6 : 5.5}/>
  </g>;
}

function Diagram({ children }: { children: ReactNode }) {
  return <svg className="scene-diagram" viewBox="0 0 600 500" preserveAspectRatio="none" aria-hidden="true">{children}</svg>;
}

function MapPlan() {
  return <g className="scene-map-plan">
    <path className="scene-blocks" d="M28 36h90l18 64-91 23zM166 10l89 9 32 73-130 11zm156 27 103 19-15 83-76-11zm134 5 113-13 17 85-130 19ZM25 164l81-18 32 97-100 22zm169-20 72-15 28 75-78 23zm160 17 71 11-7 93-92 6zm124 14 108-16v98l-120 5ZM16 309l127-33 20 81-140 34zm205-45 87-17 8 112-108 9zm141 38 81-11 1 91-81-6zm131 9 90-11-1 81-88 7zM42 425l133-28 25 101H51zm204 0 101-16 21 91H261zm155-8 182 9v74H419z"/>
    <path className="scene-streets" d="M91-20 206 500M269-20l64 208 49 312M443-10l-8 202 22 141 35 167M-10 151l223-34 116 28 277 1M-20 295l239-54 131 42 257-2M-10 415l174-31 200 19 244-8M105 161l92 73m129 63 111-17M115 97l71-11m254 104 93 54M257 409l-31 72"/>
    <path className="scene-avenue" d="M-15 472c105-57 132-108 212-179S359 137 446 90 536 59 614 57"/>
  </g>;
}

export function MedicineScene() {
  return <>
    <div className="medicine-orbit" aria-hidden="true"/>
    <div className="medicine-products" data-beat="products">
      <img className="medicine-carton" data-beat="carton" src={carton} width="660" height="389" fetchPriority="low" decoding="async" alt="Illustrative carton labeled Paracetamol 500 mg"/>
      <img className="medicine-blister" data-beat="blister" src={blister} width="580" height="290" fetchPriority="low" decoding="async" alt="Illustrative blister pack labeled Cetirizine 10 mg"/>
      <img className="medicine-bottle" data-beat="bottle" src={bottle} width="420" height="630" fetchPriority="low" decoding="async" alt="Illustrative bottle labeled Paracetamol 120 mg per 5 mL"/>
    </div>
    <Diagram>
      <Line beat="line-carton" d="M196 205 154 138H84"/>
      <Dot beat="marker-carton" x={196} y={205}/>
      <Line beat="line-blister" d="M414 155 461 128H553"/>
      <Dot beat="marker-blister" x={414} y={155}/>
      <Line beat="line-bottle" d="M359 343 443 370H553"/>
      <Dot beat="marker-bottle" x={359} y={343}/>
    </Diagram>
    <Panel className="medicine-label-carton scene-label" beat="label-carton"><strong>Paracetamol</strong><small>500 mg · Tablet</small></Panel>
    <Panel className="medicine-label-blister scene-label" beat="label-blister"><strong>Cetirizine</strong><small>10 mg · Tablet</small></Panel>
    <Panel className="medicine-label-bottle scene-label" beat="label-bottle"><strong>Paracetamol</strong><small>120 mg/5 mL · Suspension</small></Panel>
    <Panel className="medicine-search-preview" beat="medicine-search">
      <Icon name="search" size={18}/><strong>Search brand or generic name</strong>
      <span data-beat="medicine-tools">Compare prices <b>·</b> Check stock</span>
    </Panel>
  </>;
}

export function PharmacyScene() {
  return <>
    <div className="pharmacy-photo" data-beat="storefront">
      <img src={storefront} srcSet={`${storefrontSmall} 480w, ${storefront} 960w`} sizes="(max-width: 759px) 70vw, 40vw" width="960" height="541" loading="lazy" decoding="async" alt="Illustrative neighborhood pharmacy with a sage green storefront"/>
    </div>
    <div className="showcase-pharmacy-map" data-beat="pharmacy-map" aria-hidden="true">
      <Diagram><MapPlan/></Diagram>
    </div>
    <Diagram>
      <Line beat="pharmacy-route" route d="M256 392 308 355 357 358 383 307 443 316 474 273 469 194"/>
      <Line beat="pharmacy-line-one" d="M469 194 500 153h60"/>
      <Line beat="pharmacy-line-two" d="M337 294 299 258h-61"/>
      <Dot beat="current-location" x={256} y={392} kind="location"/>
      <Dot beat="pharmacy-pin-one" x={469} y={194} kind="pin"/>
      <Dot beat="pharmacy-pin-two" x={337} y={294} kind="pin"/>
    </Diagram>
    <Panel className="pharmacy-label-one scene-label" beat="pharmacy-label-one"><strong>Pharmacy A</strong><small>Sample listing</small></Panel>
    <Panel className="pharmacy-label-two scene-label" beat="pharmacy-label-two"><strong>Pharmacy B</strong><small>Sample listing</small></Panel>
    <Panel className="pharmacy-selected" beat="pharmacy-focus">
      <Icon name="pin" size={19}/><span><strong>Compare pharmacy listings</strong><small>Hours, delivery, and sample medicines</small></span>
    </Panel>
  </>;
}

export function AmbulanceScene() {
  return <>
    <div className="showcase-ambulance-map" data-beat="ambulance-map" aria-hidden="true"><Diagram><MapPlan/></Diagram></div>
    <img className="ambulance-vehicle" data-beat="vehicle" src={vehicle} width="1000" height="667" loading="lazy" decoding="async" alt="Illustrative white ambulance with a red stripe"/>
    <Diagram>
      <Line beat="ambulance-route" route d="M142 323 188 319 213 354 295 368 328 419 455 419 486 360"/>
      <Line beat="pickup-line" d="M142 323 108 359H50"/>
      <Line beat="provider-line" d="M486 360 529 333h38"/>
      <Dot beat="pickup-pin" x={142} y={323} kind="location"/>
      <Dot beat="provider-pin" x={486} y={360} kind="pin"/>
    </Diagram>
    <Panel className="pickup-label scene-label" beat="pickup-label"><strong>Pickup area</strong><small>Example location</small></Panel>
    <Panel className="provider-label scene-label" beat="provider-label"><strong>Provider location</strong><small>Example listing</small></Panel>
    <Panel className="ambulance-access" beat="ambulance-access">
      <Icon name="phone" size={18}/><span><strong>Contact a provider</strong><small>Confirm coverage and service directly</small></span>
    </Panel>
  </>;
}

function SampleDocument({ scan = false }: { scan?: boolean }) {
  return <div className="sample-document">
    <span className="sample-document-header"><b>Rx</b><span>Sample prescription<small>Fictional document</small></span></span>
    <span className="sample-rule"/>
    {prescriptionEntries.map(({ name, strokes }, index) => <span className="sample-entry" key={name}>
      <svg className="sample-ink" viewBox="0 0 172 30" aria-hidden="true">
        {strokes.map(stroke => <path key={stroke} d={stroke}/>)}
      </svg>
      {scan && <i data-beat={`recognition-${index + 1}`}/>}
    </span>)}
    <span className="sample-rule sample-rule-short"/>
    <small>For illustration only</small>
  </div>;
}

export function PrescriptionScene() {
  return <>
    <div className="prescription-sheet" data-beat="document" aria-hidden="true"><SampleDocument/></div>
    <div className="prescription-phone" data-beat="phone" aria-hidden="true">
      <div className="prescription-camera"/>
      <div className="prescription-screen">
        <span className="prescription-screen-label">Document preview</span>
        <div className="prescription-capture">
          <SampleDocument scan/>
          <div className="prescription-brackets" data-beat="brackets"><i/><i/><i/><i/></div>
          <div className="prescription-beam" data-beat="scan"/>
        </div>
        <div className="prescription-shutter"/>
      </div>
    </div>
    <Diagram>
      <Line beat="recognition-line-1" d="M375 234h20l28 24h44"/>
      <Line beat="recognition-line-2" d="M375 265h18l22 28h52"/>
    </Diagram>
    <Panel className="prescription-recognition" beat="prescription-panel">
      <span className="recognition-heading">Example text</span>
      {prescriptionEntries.map(({ name }, index) => <strong key={name} data-beat={`recognized-text-${index + 1}`}>
        <Icon name="check" size={14}/> {name.replace(' mg', '\u00a0mg')}
      </strong>)}
    </Panel>
    <Panel className="prescription-workflow" beat="prescription-workflow">
      <strong>Image</strong><Icon name="arrow" size={13}/><strong>Recognize</strong><Icon name="arrow" size={13}/><strong>Identify</strong><Icon name="arrow" size={13}/><strong>Search</strong>
    </Panel>
  </>;
}
