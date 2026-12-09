import { useEffect, useState } from 'react';

import { useReducedMotion } from '../hooks/useReducedMotion';
import { useSpotlight } from '../hooks/useSpotlight';

// Número que "cuenta" hasta su valor. Se usa como tarjeta-filtro en el listado.
interface Props {
  label: string;
  value: number;
  colorClass: string; // ej. "text-sev-critical"
  active: boolean;
  onClick: () => void;
  delayMs?: number;
}

export function StatCounter({ label, value, colorClass, active, onClick, delayMs = 0 }: Props): React.JSX.Element {
  const reduced = useReducedMotion();
  const spotlight = useSpotlight();
  const [shown, setShown] = useState(0);

  useEffect(() => {
    if (reduced) return;
    let frame = 0;
    const start = performance.now();
    const tick = (now: number): void => {
      const progress = Math.min((now - start) / 700, 1);
      setShown(Math.round(value * progress));
      if (progress < 1) frame = requestAnimationFrame(tick);
    };
    frame = requestAnimationFrame(tick);
    return () => cancelAnimationFrame(frame);
  }, [value, reduced]);

  return (
    <button
      type="button"
      onClick={onClick}
      onPointerMove={spotlight}
      aria-pressed={active}
      className={`glass spotlight animate-fade-up cursor-pointer px-4 py-4 lg:px-6 lg:py-5 text-left transition-transform duration-200 hover:-translate-y-1 ${
        active ? 'ring-1 ring-white/60 bg-white/[0.04]' : ''
      }`}
      style={{ animationDelay: `${delayMs}ms` }}
    >
      <span className={`block font-mono text-3xl font-bold lg:text-4xl ${colorClass}`}>{reduced ? value : shown}</span>
      <span className="text-xs uppercase tracking-widest text-cyber-muted">{label}</span>
    </button>
  );
}
