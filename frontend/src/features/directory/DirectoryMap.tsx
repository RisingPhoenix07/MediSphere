import { lazy, Suspense, useContext, useState } from 'react';
import { AnimatePresence } from 'motion/react';
import * as m from 'motion/react-m';
import { MotionSettings } from '../../motion/MotionProvider';
import { servicePanel } from '../../motion/tokens';
import Icon from '../../components/Icon';
import Modal from '../../components/Modal';
import pharmacyMap from '../../assets/directory/pharmacy-map.webp';
import ambulanceMap from '../../assets/directory/ambulance-map.webp';
import type { Ambulance, Pharmacy } from './directory.data';

const ServiceWorkflow = lazy(() => import('../../motion/ServiceWorkflow'));

const pharmacyMarkers: Record<string, [number, number]> = {
  'pharmacy-0': [13, 43],
  'pharmacy-1': [46, 15],
  'pharmacy-2': [17, 24],
  'pharmacy-3': [81, 47],
  'pharmacy-4': [15, 96],
  'pharmacy-5': [92, 73],
};

const ambulanceMarkers: Record<string, [number, number]> = {
  'ambulance-0': [66, 74],
  'ambulance-1': [88, 22],
  'ambulance-2': [28, 51],
  'ambulance-3': [65, 13],
  'ambulance-4': [85, 35],
  'ambulance-5': [78, 17],
  'ambulance-6': [58, 90],
  'ambulance-7': [93, 16],
};

export default function DirectoryMap({ kind, selected }: { kind: 'pharmacy' | 'ambulance'; selected: Pharmacy | Ambulance | null }) {
  const { reduced } = useContext(MotionSettings);
  const [zoom, setZoom] = useState(1);
  const [expanded, setExpanded] = useState(false);
  const pharmacy = kind === 'pharmacy';
  const title = pharmacy ? 'Pharmacy Locations' : 'Nearby Ambulances';
  // These positions are illustrative anchors on the existing map images.
  const marker = selected && (pharmacy ? pharmacyMarkers[selected.id] : ambulanceMarkers[selected.id]);

  function map() {
    return <div className="map-canvas">
      <div className="map-layer" style={{
        transform: `scale(${zoom})`,
        transformOrigin: marker ? `${marker[0]}% ${marker[1]}%` : 'center',
      }}>
        <img src={pharmacy ? pharmacyMap : ambulanceMap} alt={pharmacy ? 'Illustrative map of pharmacy locations in Dhaka' : 'Illustrative map of ambulance locations in Dhaka'}/>
        {marker && pharmacy && <span key={selected?.id} className="map-marker" style={{ left: `${marker[0]}%`, top: `${marker[1]}%` }}><span className="map-marker-icon"><Icon name={pharmacy ? "store" : "ambulance"} size={17}/></span></span>}
        {!pharmacy && <AnimatePresence initial={false}>
          {marker && <m.span key={selected?.id} className="map-marker ambulance-motion-marker"
            style={{ left: `${marker[0]}%`, top: `${marker[1]}%` }} transformTemplate={(_, transform) => `translate(-50%, -50%) ${transform === 'none' ? '' : transform}`}
            {...(!reduced ? servicePanel : {})}>
            <svg viewBox="0 0 44 44" aria-hidden="true">
              <m.circle cx="22" cy="22" r="17" fill="none" stroke="currentColor" strokeWidth="1.5"
                initial={false} whileInView={reduced ? undefined : { pathLength: [0, 1], opacity: [.3, 1] }}/>
            </svg><span className="map-marker-icon"><Icon name="ambulance" size={17}/></span>
          </m.span>}
        </AnimatePresence>}
      </div>
      <div className="map-zoom">
        <button aria-label="Zoom in" type="button" disabled={zoom >= 2} onClick={() => setZoom(Math.min(zoom + .25, 2))}><Icon name="plus" size={16}/></button>
        <button aria-label="Zoom out" type="button" disabled={zoom <= 1} onClick={() => setZoom(Math.max(zoom - .25, 1))}><Icon name="minus" size={16}/></button>
      </div>
    </div>;
  }

  function caption(inline = false) {
    return selected ? <div className="map-caption" role={inline ? "status" : undefined}><div key={selected.id} className="map-selection">
      <strong>{selected.name}</strong><span>{selected.kind === 'pharmacy' ? selected.address : selected.area}</span>
      <span>{pharmacy ? 'Sample location · route preview unavailable' : 'Sample provider · marker is illustrative'}</span>
    </div></div> :
      <div className="map-caption"><span className="map-key"/> Sample locations in Dhaka</div>;
  }

  return <section className={`directory-map ${kind}-map`} id="directory-map" aria-labelledby="directory-map-title" tabIndex={-1}>
    <div className="map-header"><Icon name="pin" size={17}/><h3 id="directory-map-title">{title}</h3>
      <button type="button" className="icon-button" aria-label="Expand map" onClick={() => setExpanded(true)}><Icon name="expand" size={15}/></button>
    </div>
    {map()}
    {caption(true)}
    {!pharmacy && <Suspense fallback={null}><ServiceWorkflow/></Suspense>}
    {expanded && <Modal immediate={!pharmacy} title={title} onClose={() => setExpanded(false)}>{map()}{caption()}</Modal>}
  </section>;
}
