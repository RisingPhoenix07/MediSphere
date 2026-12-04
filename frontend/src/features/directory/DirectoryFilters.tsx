import { useState } from 'react';
import Icon from '../../components/Icon';
import type { Listing } from './directory.data';
import { filters, priceLimits, sorts } from './directory.filters';
import type { FilterGroup, SelectedFilters } from './directory.filters';
import type { DirectoryKind } from './directory.types';

export function SortSelect({ kind, value, onChange, showLabel = false }: {
  kind: DirectoryKind; value: string; onChange: (value: string) => void; showLabel?: boolean;
}) {
  return <label className="directory-sort">
    <span className={showLabel ? undefined : 'sr-only'}>Sort by{showLabel ? ':' : ''}</span>
    <select value={value} onChange={event => onChange(event.target.value)}>
      <option value="">Recommended</option>
      {sorts[kind].map(({ label }) => <option key={label}>{label}</option>)}
    </select>
  </label>;
}

function Choices({ group, choicesFrom, selected, onChange }: {
  group: FilterGroup; choicesFrom: Listing[]; selected: string[]; onChange: (next: string[]) => void;
}) {
  const [expanded, setExpanded] = useState(false);
  const visible = expanded ? group.choices : group.choices.slice(0, group.preview ?? group.choices.length);
  return <details className="filter-group" open>
    <summary>{group.label}<Icon name="chevron" size={15}/></summary>
    <div className="filter-options">
      {visible.map((choice, index) => <label key={choice.label}>
        <input type={group.single ? 'radio' : 'checkbox'} name={group.label}
          checked={selected.includes(choice.label) || (group.single === true && selected.length === 0 && index === 0)}
          onChange={event => onChange(group.single ? [choice.label] : event.target.checked ?
            [...selected, choice.label] : selected.filter(value => value !== choice.label))}/>
        {choice.label}
        {(!group.single || index > 0) && <span>({choicesFrom.filter(choice.matches).length})</span>}
      </label>)}
      {group.preview && <button type="button" className="text-button" aria-expanded={expanded} onClick={() => setExpanded(!expanded)}>{expanded ? 'Show Less' : 'Show More'}</button>}
    </div>
  </details>;
}

function PriceField({ label, value, onCommit }: { label: string; value: number; onCommit: (value: number) => void }) {
  const [editing, setEditing] = useState<string | null>(null);
  return <label>
    <span aria-hidden="true">৳</span>
    <input type="number" value={editing ?? value} aria-label={label}
      onFocus={() => setEditing(String(value))}
      onChange={event => setEditing(event.target.value)}
      onBlur={event => {
        if (event.target.value !== '' && Number.isFinite(event.target.valueAsNumber)) onCommit(event.target.valueAsNumber);
        setEditing(null);
      }}
      onKeyDown={event => { if (event.key === 'Enter') event.currentTarget.blur(); }}/>
  </label>;
}

function PriceFilter({ kind, price, onChange }: { kind: 'medicine' | 'ambulance'; price: readonly [number, number]; onChange: (next: [number, number]) => void }) {
  const [floor, ceiling] = priceLimits[kind];
  const [min, max] = price;
  return <details className="filter-group" open>
    <summary>Price Range<Icon name="chevron" size={15}/></summary>
    <div className="range-sliders">
      <div className="range-track" style={{ left: `${(min - floor) / (ceiling - floor) * 100}%`, right: `${(ceiling - max) / (ceiling - floor) * 100}%` }}/>
      <input type="range" min={floor} max={ceiling} value={min} aria-label="Minimum price slider" onChange={event => onChange([Math.min(+event.target.value, max), max])}/>
      <input type="range" min={floor} max={ceiling} value={max} aria-label="Maximum price slider" onChange={event => onChange([min, Math.max(+event.target.value, min)])}/>
    </div>
    <div className="price-inputs">
      <PriceField label="Minimum price" value={min} onCommit={value => onChange([Math.min(Math.max(value, floor), max), max])}/>
      <span>–</span>
      <PriceField label="Maximum price" value={max} onCommit={value => onChange([min, Math.max(Math.min(value, ceiling), min)])}/>
    </div>
  </details>;
}

export default function DirectoryFilters({ kind, items, selected, price, sort, onFilter, onPrice, onSort, onClear }: {
  kind: DirectoryKind; items: Listing[]; selected: SelectedFilters; price: readonly [number, number]; sort: string;
  onFilter: (label: string, values: string[]) => void; onPrice: (price: [number, number]) => void; onSort: (value: string) => void; onClear: () => void;
}) {
  const [open, setOpen] = useState(false);
  return <aside className={open ? 'directory-filters filters-open' : 'directory-filters'} aria-label="Filters">
    <div className="filter-title">
      <h2><Icon name="filter" size={18}/> Filters</h2>
      <button type="button" className="text-button mobile-filter-toggle" aria-expanded={open} aria-controls="filter-controls" onClick={() => setOpen(!open)}>{open ? 'Hide filters' : 'Show filters'}</button>
      <button type="button" className="text-button clear-filters" onClick={onClear}>Clear All</button>
    </div>
    <div id="filter-controls">
      <div className="filter-controls-inner">
      {filters[kind].map((group, index) => <div key={group.label}>
        <Choices group={group} choicesFrom={items} selected={selected[group.label] ?? []} onChange={values => onFilter(group.label, values)}/>
        {index === 1 && kind !== 'pharmacy' && <PriceFilter kind={kind} price={price} onChange={onPrice}/>}
      </div>)}
      <details className="filter-group" open>
        <summary>Sort By<Icon name="chevron" size={15}/></summary>
        <SortSelect kind={kind} value={sort} onChange={onSort}/>
      </details>
      </div>
    </div>
  </aside>;
}
