import * as m from 'motion/react-m';
import { useLayoutEffect, useRef, useId } from 'react';
import type { ReactNode } from 'react';
import Icon from './Icon';
export default function Modal({ title, onClose, children, immediate = false, titleLayoutId }: { immediate?: boolean; titleLayoutId?: string; title: string; onClose: () => void; children: ReactNode }) {
  const ref = useRef<HTMLDialogElement>(null);
  const titleId = useId();
  useLayoutEffect(() => {
    const dialog = ref.current;
    const previous = document.activeElement;
    if (dialog && !dialog.open) dialog.showModal();
    return () => { if (dialog?.open) dialog.close(); if (previous instanceof HTMLElement && previous.isConnected && document.activeElement === document.body) previous.focus(); };
  }, []);
  return <dialog ref={ref} className={immediate ? "modal" : "modal modal-animate"} aria-labelledby={titleId} onCancel={e => { e.preventDefault(); onClose(); }} onClick={e => { if (e.target === e.currentTarget) { const r = e.currentTarget.getBoundingClientRect(); if (e.clientX < r.left || e.clientX > r.right || e.clientY < r.top || e.clientY > r.bottom) onClose(); } }}>
    <div className="modal-header">{titleLayoutId ? <m.h2 id={titleId} layoutId={titleLayoutId}>{title}</m.h2> : <h2 id={titleId}>{title}</h2>}<button className="icon-button" aria-label="Close dialog" onClick={onClose}><Icon name="close"/></button></div>
    {children}
  </dialog>;
}
