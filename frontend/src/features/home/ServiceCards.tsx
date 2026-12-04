import Icon from '../../components/Icon';
import { services, benefits } from './home.data';
import Link from '../../router/Link';
export function BenefitStrip() {
  return <section className="benefit-strip" aria-label="Platform features"><div className="container benefits">{benefits.map(item => <div className="benefit" key={item.title}><Icon name={item.icon} size={30}/><div><h2>{item.title}</h2><p>{item.description}</p></div></div>)}</div></section>;
}
export default function ServiceCards({ onPrescription }: { onPrescription: () => void }) {
  return <section className="container services" id="services" aria-labelledby="services-title">
    <h2 id="services-title">What would you like to do?</h2>
    <div className="service-grid">{services.map(service => {
      const className = `service-card ${service.color}`;
      const content = <>
        <span className="card-icon"><Icon name={service.icon} size={37}/></span>
        <span className="card-text"><strong>{service.title}</strong><span>{service.description}</span></span>
        <span className="card-arrow"><Icon name="arrow" size={19}/></span>
      </>;
      return service.action === 'prescription' ?
        <button key={service.action} type="button" className={className} onClick={onPrescription}>{content}</button> :
        <Link key={service.action} className={className} to={{ page: service.action }}>{content}</Link>;
    })}</div>
  </section>;
}
