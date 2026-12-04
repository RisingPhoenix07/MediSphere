import Icon from '../../components/Icon';
import { benefits } from './home.data';

export default function BenefitStrip() {
  return <section className="benefit-strip" aria-label="Platform features">
    <div className="container benefits">{benefits.map((item, index) => <div className="benefit" key={item.title}>
      <span className="benefit-icon" data-hero-beat="benefit-icon"><Icon name={item.icon} size={30}/></span>
      <div data-hero-beat="benefit-copy"><h2>{item.title}</h2><p>{item.description}</p></div>
      {index < benefits.length - 1 && <i className="benefit-rule" data-hero-beat="benefit-rule" aria-hidden="true"/>}
    </div>)}</div>
  </section>;
}
