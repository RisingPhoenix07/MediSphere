import { useLayoutEffect, useRef, useState } from 'react';
import { animate } from 'motion/react';
import { taka } from './directory.data';
import { ease } from '../../motion/tokens';

export default function AnimatedStatNumber({ value, currency = false, reduced }: {
  value: number; currency?: boolean; reduced: boolean;
}) {
  const element = useRef<HTMLSpanElement>(null);
  const displayed = useRef(value);
  const [initial] = useState(value);
  const format = (amount: number) => currency ? taka(amount, 2) : String(Math.round(amount));

  useLayoutEffect(() => {
    const node = element.current;
    if (!node) return;
    const from = displayed.current;
    if (reduced || from === value) {
      displayed.current = value;
      node.textContent = format(value);
      return;
    }
    const control = animate(from, value, {
      duration: .25,
      ease,
      onUpdate: latest => {
        displayed.current = latest;
        const text = format(latest);
        if (node.textContent !== text) node.textContent = text;
      },
    });
    return () => control.stop();
  }, [value, currency, reduced]);

  return <><span aria-hidden="true" ref={element}>{format(initial)}</span><span className="sr-only">{format(value)}</span></>;
}
