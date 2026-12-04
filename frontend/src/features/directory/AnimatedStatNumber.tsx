import { useEffect, useRef } from 'react';
import { animate } from 'motion/react';
import { taka } from './directory.data';
import { ease } from '../../motion/tokens';

export default function AnimatedStatNumber({ value, currency = false, reduced }: {
  value: number; currency?: boolean; reduced: boolean;
}) {
  const element = useRef<HTMLSpanElement>(null);
  const previous = useRef(value);
  const format = (amount: number) => currency ? taka(amount, 2) : String(Math.round(amount));

  useEffect(() => {
    const from = previous.current;
    previous.current = value;
    if (!element.current) return;
    if (reduced || from === value) {
      element.current.textContent = format(value);
      return;
    }
    const control = animate(from, value, {
      duration: .25,
      ease,
      onUpdate: latest => {
        if (element.current) element.current.textContent = format(latest);
      },
    });
    return () => control.stop();
  }, [value, currency, reduced]);

  return <><span aria-hidden="true" ref={element}>{format(value)}</span><span className="sr-only">{format(value)}</span></>;
}
