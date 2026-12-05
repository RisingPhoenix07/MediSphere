import goalIcon from '../assets/sdg/sdg-goal-3.png';
import wordmark from '../assets/sdg/sdg-wordmark.png';
import illustration from '../assets/sdg/universal-healthcare-illustration.webp';
import Icon from './Icon';
import type { IconName } from './Icon';

export const siteFooterArtwork = { goalIcon, wordmark, illustration };

const alignment = [
  {
    icon: 'pill',
    title: 'Essential Medicine Access',
    description: 'MediSphere demonstrates medicine discovery and comparison workflows that could help people explore available medicine options.',
  },
  {
    icon: 'tag',
    title: 'Affordability & Price Transparency',
    description: 'Sample price comparisons illustrate how digital tools could help users make more informed healthcare purchasing decisions.',
  },
  {
    icon: 'pin',
    title: 'Healthcare Service Discovery',
    description: 'Pharmacy and ambulance directories demonstrate ways to reduce informational barriers when searching for healthcare services.',
  },
  {
    icon: 'users',
    title: 'Inclusive Healthcare Access',
    description: 'Blood Donation and other prototype workflows explore ways digital technology could support more accessible healthcare coordination.',
  },
] satisfies { icon: IconName; title: string; description: string }[];

export default function SiteFooter({ artwork = siteFooterArtwork }: { artwork?: typeof siteFooterArtwork }) {
  return <footer className="site-footer">
    <section className="impact-mission" aria-labelledby="impact-title">
      <div className="container impact-mission-inner">
        <div className="impact-mission-copy">
          <div className="impact-goal">
            <div className="impact-goal-tile">
              <img src={artwork.goalIcon} alt="Official Goal 3 icon" width="1500" height="1500" loading="lazy" decoding="async"/>
            </div>
            <div>
              <p className="impact-eyebrow">Our commitment to the global goals</p>
              <p className="impact-goal-name">SDG 3 — Good Health and Well-Being</p>
            </div>
          </div>
          <p className="impact-target">Target 3.8 — Universal Health Coverage</p>
          <h2 id="impact-title">Healthcare Access <span>for Everyone.</span></h2>
          <p className="impact-lead">A healthier future begins with accessible healthcare.</p>
          <p className="impact-definition">Universal Health Coverage means ensuring that everyone can access quality essential healthcare services and safe, effective, quality and affordable essential medicines and vaccines without experiencing financial hardship.</p>
        </div>
        <figure className="impact-illustration">
          <img src={artwork.illustration} alt="A clinician speaking with an older woman in front of a globe linked by network lines." width="1080" height="810" loading="lazy" decoding="async"/>
        </figure>
      </div>
    </section>

    <section className="impact-alignment" aria-labelledby="impact-alignment-title">
      <div className="container">
        <div className="impact-alignment-intro">
          <h3 id="impact-alignment-title">How MediSphere Aligns with SDG 3.8</h3>
          <p>MediSphere explores how digital healthcare discovery can reduce informational barriers, improve medicine price transparency, and make healthcare resources easier to find through prototype workflows.</p>
        </div>
        <ul className="impact-focus">
          {alignment.map(area => <li key={area.icon}>
            <span className="impact-focus-icon"><Icon name={area.icon}/></span>
            <div><h4>{area.title}</h4><p>{area.description}</p></div>
          </li>)}
        </ul>
        <p className="impact-vision">We envision a future where access to healthcare information is not limited by complexity, location, or financial uncertainty.</p>
      </div>
    </section>

    <section className="impact-resources" aria-labelledby="impact-resources-title">
      <div className="container impact-resources-inner">
        <img src={artwork.wordmark} alt="Official Sustainable Development Goals wordmark with the 17-colour wheel" width="2459" height="450" loading="lazy" decoding="async"/>
        <div>
          <h3 id="impact-resources-title">United Nations resources</h3>
          <p>Goal 3 includes Target 3.8, MediSphere’s focus for this prototype.</p>
          <a className="impact-resource-link" href="https://sdgs.un.org/goals/goal3">
            <span>Explore Sustainable Development Goal 3</span><Icon name="arrow" size={18}/>
          </a>
          <p className="impact-attribution">SDG artwork by the United Nations. MediSphere is an independent prototype. Use of the SDG artwork does not imply United Nations endorsement.</p>
        </div>
      </div>
    </section>

    <div className="impact-meta">
      <div className="container impact-meta-inner">
        <span>© {new Date().getFullYear()} MediSphere</span>
        <span>Healthcare platform · Frontend prototype</span>
      </div>
    </div>
  </footer>;
}
