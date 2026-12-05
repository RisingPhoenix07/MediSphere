import { useContext, useLayoutEffect, useRef } from 'react';
import type { ReactNode } from 'react';
import { MotionSettings } from '../../../motion/MotionProvider';
import './svg-motion.css';

export function useSceneAmbient(paused: boolean) {
  const scene = useRef<HTMLDivElement>(null);
  const { reduced } = useContext(MotionSettings);

  useLayoutEffect(() => {
    const target = scene.current;
    if (!target) return;
    const diagrams = target.querySelectorAll<SVGSVGElement>('[data-flow-diagram]');
    let visible = false;
    const update = () => {
      const running = visible && !document.hidden && !paused && !reduced;
      target.toggleAttribute('data-ambient-running', running);
      for (const svg of diagrams) {
        if (running) svg.unpauseAnimations?.();
        else svg.pauseAnimations?.();
      }
    };
    update();
    const observer = typeof IntersectionObserver !== 'undefined' ? new IntersectionObserver(([entry]) => {
      visible = entry.isIntersecting;
      update();
    }) : undefined;
    observer?.observe(target);
    document.addEventListener('visibilitychange', update);
    return () => {
      observer?.disconnect();
      document.removeEventListener('visibilitychange', update);
    };
  }, [paused, reduced]);

  return scene;
}

export function Stroke({ id, beat, d, className = '' }: { id?: string; beat: string; d: string; className?: string }) {
  return <path id={id} data-beat={beat} pathLength="1" d={d} className={`scene-line motion-stroke ${className}`}/>;
}

export function PathFlow({ path, beat, duration, offset = 0, arrow }: {
  path: string; beat: string; duration: number; offset?: number; arrow?: boolean;
}) {
  return <g data-beat={beat} className="motion-flow">
    <g>
      {arrow ? <path d="M-4-3 3 0-4 3-2 0Z"/> : <circle r="2.8"/>}
      <animateMotion dur={`${duration}s`} begin={`-${offset}s`} rotate="auto" repeatCount="indefinite">
        <mpath href={`#${path}`}/>
      </animateMotion>
    </g>
  </g>;
}

export function MotionNode({ x, y, beat, children, ring = false }: {
  x: number; y: number; beat: string; children?: ReactNode; ring?: boolean;
}) {
  return <g transform={`translate(${x} ${y})`}>
    <g className="motion-node" data-beat={beat}>
      {ring && <circle className="motion-ring" r="9"/>}
      <circle className="motion-node-base" r={children ? 10 : 4}/>
      {children ?? <circle r="1.45"/>}
    </g>
  </g>;
}
