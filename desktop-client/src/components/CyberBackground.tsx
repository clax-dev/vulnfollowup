import { useEffect, useRef } from 'react';

import { useReducedMotion } from '../hooks/useReducedMotion';

// Fondo de toda la app: rejilla de puntos, dos manchas de luz que se mueven muy despacio
// y un halo suave que sigue al ratón. Es decorativo: aria-hidden y sin eventos.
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
        className="absolute inset-0 opacity-60"
        style={{
          backgroundImage: 'radial-gradient(rgba(148,163,184,0.16) 1px, transparent 1px)',
          backgroundSize: '28px 28px',
          maskImage: 'radial-gradient(ellipse at center, black 40%, transparent 85%)',
        }}
      />
      <div className="absolute -left-40 -top-40 h-[32rem] w-[32rem] animate-drift rounded-full bg-cyber-cyan/[0.12] blur-3xl" />
      <div className="absolute -bottom-48 -right-32 h-[36rem] w-[36rem] animate-drift rounded-full bg-cyber-green/[0.08] blur-3xl [animation-delay:-9s]" />
      <div
        className="absolute inset-0 transition-opacity duration-500"
        style={{
          background:
            'radial-gradient(600px circle at var(--px, 50%) var(--py, 30%), rgba(34,211,238,0.07), transparent 45%)',
        }}
      />
    </div>
  );
}
