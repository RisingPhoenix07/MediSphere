import { useEffect, useRef } from 'react';
import bag from '../../../assets/showcase/blood-bag.webp';
import photo from '../../../assets/showcase/blood-donation.webp';
import { bloodGroups } from '../../blood/options';
import Icon from '../../../components/Icon';
import './blood-scene.css';

export default function BloodDonationScene({ paused }: { paused: boolean }) {
  const scene = useRef<HTMLDivElement>(null);

  useEffect(() => {
    const target = scene.current;
    if (!target || typeof IntersectionObserver === 'undefined') return;
    let visible = false;
    const update = () => target.toggleAttribute('data-ambient-running', visible && !document.hidden);
    const observer = new IntersectionObserver(([entry]) => { visible = entry.isIntersecting; update(); });
    observer.observe(target);
    document.addEventListener('visibilitychange', update);
    return () => {
      observer.disconnect();
      document.removeEventListener('visibilitychange', update);
    };
  }, []);

  return <div ref={scene} className="blood-scene" data-paused={paused || undefined}>
    <div className="blood-bag" data-beat="blood-bag">
      <img src={bag} alt="" width={680} height={816} loading="lazy" decoding="async"/>
    </div>
    <div className="blood-cells" aria-hidden="true">
      {['cell-1', 'cell-2', 'cell-3', 'drop-1', 'drop-2'].map(id =>
        <div key={id} className={`blood-particle blood-${id}`} data-beat={id}><i/></div>)}
    </div>
    <svg className="scene-diagram blood-diagram" viewBox="0 0 600 500" preserveAspectRatio="none" aria-hidden="true">
      <path className="scene-line" pathLength="1" d="M260 198L347 114H520" data-beat="blood-line-groups"/>
      <path className="scene-line" pathLength="1" d="M247 302L356 342H553" data-beat="blood-line-discovery"/>
    </svg>
    <aside className="scene-panel blood-groups" aria-label="Blood groups">
      <strong data-beat="blood-group-title">Blood groups</strong>
      <div>{bloodGroups.map((group, index) => <span key={group} data-beat={`blood-group-${index}`}>{group}</span>)}</div>
    </aside>
    <div className="blood-volunteer" data-beat="blood-photo">
      <img src={photo} alt="Illustrative photo of a volunteer and healthcare worker at a donation center" width={640} height={427} loading="lazy" decoding="async"/>
    </div>
    <aside className="scene-panel blood-discovery" data-beat="blood-discovery" aria-label="Illustrative donor discovery">
      <strong>Donor discovery preview</strong>
      <p><Icon name="drop" size={14}/> Select a blood group</p>
      <p><Icon name="pin" size={14}/> Choose a location</p>
      <p><Icon name="search" size={14}/> Find donors and centers</p>
      <p><Icon name="shield" size={14}/> Coordinate requests through a hospital</p>
    </aside>
  </div>;
}
