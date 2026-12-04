import type { ReactNode } from 'react';
import Icon from '../../../components/Icon';
import Link from '../../../router/Link';
import { useShowcaseMotion } from './useShowcaseMotion';
import type { Timeline } from './useShowcaseMotion';
import { AmbulanceScene, MedicineScene, PharmacyScene, PrescriptionScene } from './Scenes';
import { ambulance, medicine, pharmacy, prescription } from './timelines';
import './showcase.css';

type ShowcaseFeature = {
  id: 'medicines' | 'pharmacies' | 'ambulance' | 'prescription';
  category: string;
  headline: string[];
  description: string;
  cta: string;
  note: string;
  timeline: Timeline;
  Scene: () => ReactNode;
};

const features: ShowcaseFeature[] = [
  {
    id: 'medicines',
    category: 'Medicine discovery',
    headline: ['Find the right', 'medicine.', 'At the right price.'],
    description: 'Search by brand or generic name and compare the prices and stock shown in pharmacy listings.',
    cta: 'Find Medicine',
    note: 'Illustrative packaging and search tools',
    timeline: medicine,
    Scene: MedicineScene,
  },
  {
    id: 'pharmacies',
    category: 'Local pharmacy search',
    headline: ['Your nearest', 'pharmacy is closer', 'than you think.'],
    description: 'Explore pharmacies by area. Compare listed hours, delivery options, and sample medicines before planning a visit.',
    cta: 'Explore Nearby Pharmacies',
    note: 'Illustrative storefront, map and route',
    timeline: pharmacy,
    Scene: PharmacyScene,
  },
  {
    id: 'ambulance',
    category: 'Ambulance finder',
    headline: ['When every', 'moment', 'matters.'],
    description: 'Find nearby ambulance provider listings and open their contact options to confirm service directly.',
    cta: 'Find an Ambulance',
    note: 'Illustrative route. No live dispatch or arrival times.',
    timeline: ambulance,
    Scene: AmbulanceScene,
  },
  {
    id: 'prescription',
    category: 'Prescription preview',
    headline: ['Your prescription.', 'Simplified.'],
    description: 'Choose a prescription image or PDF to preview file selection. Your file stays on your device.',
    cta: 'Upload Prescription',
    note: 'Fictional prescription. Example recognition is illustrative and not medically verified. Text recognition is not available.',
    timeline: prescription,
    Scene: PrescriptionScene,
  },
];

function FeatureChapter({ feature, index, onPrescription }: {
  feature: ShowcaseFeature;
  index: number;
  onPrescription: () => void;
}) {
  const section = useShowcaseMotion(feature.timeline);
  const { id, category, headline, description, cta, note, Scene } = feature;
  const titleId = `showcase-${id}-title`;
  const action = <>{cta}<span data-beat="cta-arrow" aria-hidden="true"><Icon name="arrow" size={18}/></span></>;

  return <section ref={section} className={`showcase-chapter showcase-${id}`} aria-labelledby={titleId}>
    <div className="showcase-sticky">
      <div className="showcase-stage">
        <div className="showcase-copy">
          <div className="showcase-kicker" data-beat="index">
            <span className="showcase-number">{String(index + 1).padStart(2, '0')} / 04</span>
            <span>{category}</span>
          </div>
          <h2 id={titleId} className="showcase-title">
            {headline.map((line, lineIndex) => <span className="showcase-mask" key={line}>
              <span data-beat={`title-${['one', 'two', 'three'][lineIndex]}`}>{line}{' '}</span>
            </span>)}
          </h2>
          <p className="showcase-description" data-beat="description">{description}</p>
          {id === 'prescription'
            ? <button className="showcase-cta" data-beat="cta-emphasis" type="button" onClick={onPrescription}>{action}</button>
            : <Link className="showcase-cta" data-beat="cta-emphasis" to={{ page: id }}>{action}</Link>}
        </div>
        <figure className="showcase-visual">
          <div className="showcase-art" data-beat="stage-exit"><Scene/></div>
          <figcaption>{note}</figcaption>
        </figure>
        <div className="showcase-rail" aria-hidden="true">
          {features.map((item, position) => <span key={item.id} className={position < index ? 'showcase-past' : undefined}>
            {position === index && <i data-beat="progress"/>}
          </span>)}
        </div>
      </div>
    </div>
  </section>;
}

export default function FeatureShowcase({ onPrescription }: { onPrescription: () => void }) {
  return <div className="feature-showcase" id="services" tabIndex={-1}>
    {features.map((feature, index) => <FeatureChapter key={feature.id} feature={feature} index={index} onPrescription={onPrescription}/>)}
  </div>;
}
