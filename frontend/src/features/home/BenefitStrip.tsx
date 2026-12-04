import { useLayoutEffect, useRef } from 'react';
import { inView } from 'motion/react';
import Icon from '../../components/Icon';
import { benefits } from './home.data';

function useScrollReveal() {
  const section = useRef<HTMLElement>(null);

  useLayoutEffect(() => {
    if (!section.current || !('IntersectionObserver' in window)) return;

    const items = [...section.current.querySelectorAll<HTMLElement>('[data-home-reveal]')];
    items.forEach((item, index) => {
      item.style.setProperty('--home-reveal-index', String(index));
      item.dataset.homeReveal = 'pending';
    });

    return inView(items, item => {
      item.setAttribute('data-home-reveal', 'visible');
    }, { amount: .18 });
  }, []);

  return section;
}

export default function BenefitStrip() {
  const section = useScrollReveal();
  return <section ref={section} className="benefit-strip" aria-label="Platform features">
    <div className="container benefits">{benefits.map(item => <div className="benefit" key={item.title} data-home-reveal="">
      <Icon name={item.icon} size={30}/><div><h2>{item.title}</h2><p>{item.description}</p></div>
    </div>)}</div>
  </section>;
}
