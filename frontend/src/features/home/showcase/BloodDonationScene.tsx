import { useId } from 'react';
import { MotionNode, PathFlow, Stroke, useSceneAmbient } from './SvgMotion';
import bag from '../../../assets/showcase/blood-bag.webp';
import photo from '../../../assets/showcase/blood-donation.webp';
import { bloodGroups } from '../../blood/options';
import Icon from '../../../components/Icon';
import './blood-scene.css';

const network = [
  { label: 'Donor', x: 40, y: 436, path: 'M84 462Q64 462 40 436' },
  { label: 'Blood group', x: 84, y: 462, path: 'M143 436Q120 436 84 462' },
  { label: 'Location', x: 143, y: 436, path: 'M196 462Q173 462 143 436' },
  { label: 'Center', x: 196, y: 462, path: 'M247 436Q222 436 196 462' },
  { label: 'Request', x: 247, y: 436, path: 'M249 378Q249 414 247 436' },
] as const;

function BloodCell({ drop }: { drop: boolean }) {
  const shade = useId();
  return <svg viewBox="0 0 60 44" className="blood-floater">
    <defs>
      <radialGradient id={shade} cx={drop ? '.3' : '.48'} cy={drop ? '.24' : '.43'} r=".64">
        {drop ? <><stop stopColor="#ffd0d9"/><stop offset=".48" stopColor="#c9516c"/><stop offset="1" stopColor="#881337"/></> :
          <><stop stopColor="#94334c"/><stop offset=".31" stopColor="#a73a56"/><stop offset=".63" stopColor="#e98ea2"/><stop offset="1" stopColor="#8f2442"/></>}
      </radialGradient>
    </defs>
    <path fill={`url(#${shade})`} d={drop ? 'M30 2C27 10 17 19 17 29a13 13 0 0 0 26 0C43 19 33 10 30 2Z' :
      'M5 23C5 12 15 5 30 5S55 12 55 23c0 12-12 17-25 17S5 35 5 23Z'}/>
    {!drop && <path d="M11 19c6-11 30-13 39 0" fill="none" stroke="#ffbfcc" strokeWidth="1.2" opacity=".67"/>}
  </svg>;
}

export default function BloodDonationScene({ paused }: { paused: boolean }) {
  const scene = useSceneAmbient(paused);
  const uid = useId();
  return <div ref={scene} className="blood-scene">
    <div className="blood-bag" data-beat="blood-bag">
      <img src={bag} alt="" width={680} height={816} loading="lazy" decoding="async"/>
    </div>
    <div className="blood-cells" aria-hidden="true">
      {['cell-1', 'cell-2', 'cell-3', 'drop-1', 'drop-2'].map(id =>
        <div key={id} className={`blood-particle blood-${id}`} data-beat={id}><BloodCell drop={id.startsWith('drop')}/></div>)}
    </div>
    <svg className="scene-diagram blood-diagram" viewBox="0 0 600 500" preserveAspectRatio="none" aria-hidden="true" data-flow-diagram="">
      <Stroke id={`${uid}-groups`} beat="blood-line-groups" d="M248 190C277 190 300 170 310 138S335 93 374 93"/>
      <Stroke id={`${uid}-discovery`} beat="blood-line-discovery" d="M244 296C286 300 261 373 315 375S345 366 373 373"/>
      <Stroke id={`${uid}-network`} beat="blood-line-network" d="M244 296C211 319 214 359 249 378"/>
      <PathFlow path={`${uid}-groups`} beat="blood-flow-groups" duration={5} offset={1.3}/>
      <PathFlow path={`${uid}-discovery`} beat="blood-flow-discovery" duration={6.8} offset={3.2}/>
      <PathFlow path={`${uid}-network`} beat="blood-flow-network" duration={5.7} offset={1.5}/>
      <MotionNode x={248} y={190} beat="blood-source" ring/>
      <MotionNode x={244} y={296} beat="blood-source" ring/>
      <MotionNode x={374} y={93} beat="blood-group-node" ring/>
      <MotionNode x={373} y={373} beat="blood-discovery-node" ring/>
      {network.map(({ label, x, y, path }, index) => <g key={label} className="blood-network">
        <Stroke id={`${uid}-net-${index}`} beat={`blood-net-line-${index}`} d={path}/>
        {index % 2 === 0 && <PathFlow path={`${uid}-net-${index}`} beat={`blood-net-node-${index}`} duration={4.4 + index * .6} offset={index}/>}
        <MotionNode x={x} y={y} beat={`blood-net-node-${index}`} ring={index % 2 === 0}/>
        <text x={x} y={y + (index % 2 === 0 ? -11 : 16)} textAnchor="middle" data-beat={`blood-net-node-${index}`}>{label}</text>
      </g>)}
    </svg>
    <aside className="scene-panel blood-groups" aria-label="Blood types, without availability or compatibility information">
      <strong data-beat="blood-group-title">Blood groups</strong>
      <div>{bloodGroups.map((group, index) => <svg key={group} viewBox="0 0 38 23" role="img" aria-label={group} data-beat={`blood-group-${index}`}>
        <rect className="blood-chip-outline" x="1" y="1" width="36" height="21" rx="5" pathLength="1" data-beat={`blood-chip-${index}`}/>
        <text x="19" y="15.5" textAnchor="middle" aria-hidden="true" data-beat={`blood-type-${index}`}>{group}</text>
      </svg>)}</div>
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
