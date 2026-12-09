import { useEffect, useRef } from 'react';

import { useReducedMotion } from '../hooks/useReducedMotion';

// Fondo de toda la app: negro con una rejilla de puntos que se desvanece en los bordes
// y un halo blanco muy suave que sigue al ratón. Es decorativo: aria-hidden y sin eventos.
export function CyberBackground(): React.JSX.Element {
  const ref = useRef<HTMLDivElement>(null);
  const reduced = useReducedMotion();

  useEffect(() => {
    if (reduced) return;
    let frame = 0;
    const onMove = (e: PointerEvent): void => {
      cancelAnimationFrame(frame); // como mucho una actualización por fotograma
      frame = requestAnimationFrame(() => {
        ref.current?.style.setProperty('--px', `${e.clientX}px`);
        ref.current?.style.setProperty('--py', `${e.clientY}px`);
      });
    };
    window.addEventListener('pointermove', onMove);
    return () => {
      window.removeEventListener('pointermove', onMove);
      cancelAnimationFrame(frame);
    };
  }, [reduced]);

  return (
    <div ref={ref} aria-hidden="true" className="pointer-events-none fixed inset-0 -z-10 overflow-hidden bg-cyber-bg">
      <div
        className="absolute inset-0"
        style={{
          backgroundImage: 'radial-gradient(rgba(255,255,255,0.09) 1px, transparent 1px)',
          backgroundSize: '26px 26px',
          maskImage: 'radial-gradient(ellipse at 50% 40%, black 30%, transparent 80%)',
        }}
      />
      <div className="absolute left-[calc(50%-30rem)] top-[-20rem] h-[40rem] w-[60rem] animate-drift rounded-full bg-white/[0.035] blur-3xl" />
      <div
        className="absolute inset-0"
        style={{
          background:
            'radial-gradient(500px circle at var(--px, 50%) var(--py, 20%), rgba(255,255,255,0.045), transparent 45%)',
        }}
      />
    </div>
  );
}
