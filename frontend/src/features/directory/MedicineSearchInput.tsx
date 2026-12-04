import { useId, useState } from 'react';
import type { ComponentPropsWithoutRef, KeyboardEvent } from 'react';
import { medicineTerms, normalizeMedicineText } from './public-medicines';

const terms = [...new Set(medicineTerms.flatMap(([brand, generic]) => [brand, generic]))];
type Props = Omit<ComponentPropsWithoutRef<'input'>, 'onChange' | 'value'> & {
  value: string;
  onValueChange: (value: string) => void;
};

export default function MedicineSearchInput({ value, onValueChange, ...props }: Props) {
  const listId = useId();
  const [editing, setEditing] = useState(false);
  const [active, setActive] = useState(-1);
  const query = normalizeMedicineText(value);
  const matches = editing && query.length >= 2
    ? terms.filter(term => normalizeMedicineText(term).startsWith(query) && normalizeMedicineText(term) !== query).slice(0, 4)
    : [];
  const open = matches.length > 0;

  function close() {
    setEditing(false);
    setActive(-1);
  }

  function choose(term: string) {
    onValueChange(term);
    close();
  }

  function handleKey(event: KeyboardEvent<HTMLInputElement>) {
    if (['ArrowDown', 'ArrowUp'].includes(event.key) && (open || !editing)) {
      if (!open) {
        setEditing(true);
        return;
      }
      event.preventDefault();
      setActive(event.key === 'ArrowDown'
        ? (active + 1) % matches.length
        : active <= 0 ? matches.length - 1 : active - 1);
    } else if (open && event.key === 'Escape') {
      event.preventDefault();
      close();
    } else if (open && event.key === 'Enter' && matches[active]) {
      event.preventDefault();
      choose(matches[active]);
    } else if (event.key === 'Enter') {
      close();
    }
  }

  return <>
    <input {...props} type="search" role="combobox" autoComplete="off" aria-autocomplete="list"
      aria-expanded={open} aria-controls={open ? listId : undefined}
      aria-activedescendant={open && matches[active] ? `${listId}-${active}` : undefined}
      value={value} onChange={event => {
        onValueChange(event.target.value);
        setEditing(true);
        setActive(-1);
      }} onKeyDown={handleKey} onBlur={close}/>
    {open && <ul className="medicine-suggestions" role="listbox" aria-label="Medicine suggestions" id={listId}>
      {matches.map((term, index) => <li key={term} id={`${listId}-${index}`} role="option"
        aria-selected={index === active} onPointerDown={event => event.preventDefault()} onClick={() => choose(term)}>{term}</li>)}
    </ul>}
  </>;
}
