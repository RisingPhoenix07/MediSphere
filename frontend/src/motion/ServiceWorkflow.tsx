import { useContext, useEffect, useRef, useState, useSyncExternalStore } from 'react';
import { animate, useInView, useMotionValue, useTransform } from 'motion/react';
import * as m from 'motion/react-m';
import { MotionSettings } from './MotionProvider';
import { tween } from './tokens';
import './service-workflow.css';

const route = 'M19 48C46 48 42 19 75 19S105 53 135 53S163 26 189 26';
const nodes = [[19, 48], [75, 19], [135, 53], [189, 26]];
const ecg = 'M12 39H49L57 30L67 47L81 15L94 57L105 39H141L151 30L161 39H196';

function subscribe(update: () => void) {
  document.addEventListener('visibilitychange', update);
  return () => document.removeEventListener('visibilitychange', update);
}

function WorkflowParticle({ path, duration }: { path: string; duration: number }) {
  const progress = useMotionValue(0);
  const offsetDistance = useTransform(progress, value => `${value}%`);
  const opacity = useTransform(progress, [0, 8, 92, 100], [0, 1, 1, 0]);
  useEffect(() => {
    const control = animate(progress, 100, { duration, ease: 'linear', repeat: Infinity });
    return () => control.stop();
  }, [duration, progress]);
  return <m.circle r="2.8" className="workflow-pulse" style={{ offsetPath: `path('${path}')`, offsetDistance, opacity }}/>;
}

export default function ServiceWorkflow({ blood = false }: { blood?: boolean }) {
  const { reduced } = useContext(MotionSettings);
  const ref = useRef<HTMLDivElement>(null);
  const inView = useInView(ref);
  const visible = useSyncExternalStore(subscribe, () => !document.hidden, () => false);
  const [paused, setPaused] = useState(false);
  const running = !reduced && inView && visible && !paused;
  const path = blood ? route : ecg;
  return <div ref={ref} className={`service-workflow ${blood ? 'workflow-blood' : 'workflow-ambulance'}`}>
    <div>
      <span className="service-workflow-label">{blood ? 'Illustrative donor workflow' : 'Illustrative ECG motif'}</span>
      {blood && <p>Select blood group → Choose location → Find donors → Connect safely</p>}
      {!reduced && <button type="button" onClick={() => setPaused(value => !value)}>{paused ? 'Resume' : 'Pause'} {blood ? 'workflow' : 'ECG'} motion</button>}
    </div>
    <svg viewBox="0 0 208 66" aria-hidden="true">
      <path d={path} opacity=".24"/>
      <m.path d={path} initial={reduced ? false : { pathLength: .12 }} whileInView={{ pathLength: 1 }} viewport={{ once: true }} transition={tween('shared')}/>
      {blood && nodes.map(([x, y], index) => <g key={x} transform={`translate(${x} ${y})`}>
        <circle r="3.5"/>
        {running && <m.circle r="6" initial={{ scale: .7, opacity: .6 }}
          animate={{ scale: 1.65, opacity: 0 }} transition={{ duration: 3.4, delay: index * .5, repeat: Infinity }}/>}
      </g>)}
      {running && <WorkflowParticle path={path} duration={blood ? 9 : 11}/>}
    </svg>
  </div>;
}
