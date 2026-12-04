import { useState } from 'react';
import Icon from '../../components/Icon';
import Modal from '../../components/Modal';
import pharmacyMap from '../../assets/directory/pharmacy-map.webp';
import ambulanceMap from '../../assets/directory/ambulance-map.webp';
import type { Pharmacy } from './directory.data';

const pharmacyMarkers: Record<string, [number, number]> = {
  'pharmacy-0': [13, 43],
  'pharmacy-1': [46, 15],
  'pharmacy-2': [17, 24],
  'pharmacy-3': [81, 47],
  'pharmacy-4': [15, 96],
  'pharmacy-5': [92, 73],
};

export default function DirectoryMap({ kind, selected }: { kind: 'pharmacy' | 'ambulance'; selected: Pharmacy | null }) {
  const [zoom, setZoom] = useState(1);
  const [expanded, setExpanded] = useState(false);
  const pharmacy = kind === 'pharmacy';
  const title = pharmacy ? 'Pharmacy Locations' : 'Nearby Ambulances';
  const marker = selected && pharmacyMarkers[selected.id];

  function map() {
    return <div className="map-canvas">
      <div className="map-layer" style={{
        transform: `scale(${zoom})`,
        transformOrigin: marker ? `${marker[0]}% ${marker[1]}%` : 'center',
      }}>
        <img src={pharmacy ? pharmacyMap : ambulanceMap} alt={pharmacy ? 'Illustrative map of pharmacy locations in Dhaka' : 'Illustrative map of ambulance locations in Dhaka'}/>
        {marker && <span className="map-marker" style={{ left: `${marker[0]}%`, top: `${marker[1]}%` }}><Icon name="store" size={17}/></span>}
      </div>
      <div className="map-zoom">
        <button aria-label="Zoom in" type="button" disabled={zoom >= 2} onClick={() => setZoom(Math.min(zoom + .25, 2))}><Icon name="plus" size={16}/></button>
        <button aria-label="Zoom out" type="button" disabled={zoom <= 1} onClick={() => setZoom(Math.max(zoom - .25, 1))}><Icon name="minus" size={16}/></button>
      </div>
    </div>;
  }

  return <section className={`directory-map ${kind}-map`} id="directory-map" aria-labelledby="directory-map-title" tabIndex={-1}>
    <div className="map-header"><Icon name="pin" size={17}/><h3 id="directory-map-title">{title}</h3>
      <button type="button" className="icon-button" aria-label="Expand map" onClick={() => setExpanded(true)}><Icon name="expand" size={15}/></button>
    </div>
    {map()}
    {selected ? <div className="map-caption" role="status"><strong>{selected.name}</strong><span>{selected.address}</span><span>Sample location · route preview unavailable</span></div> :
      <div className="map-caption"><span className="map-key"/> Sample locations in Dhaka</div>}
    {expanded && <Modal title={title} onClose={() => setExpanded(false)}>{map()}<div className="map-caption">Dhaka · Sample locations</div></Modal>}
  </section>;
}
