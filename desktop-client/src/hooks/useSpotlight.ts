import type { PointerEvent } from 'react';

// Efecto "foco": guarda la posición del ratón dentro del elemento en dos variables CSS (--mx, --my).
// El CSS de la clase .spotlight pinta un halo de luz en ese punto. No hay estado de React:
// solo se cambia el estilo, así que no se vuelve a renderizar nada al mover el ratón.
export function useSpotlight(): (event: PointerEvent<HTMLElement>) => void {
  return (event) => {
    const el = event.currentTarget;
    const rect = el.getBoundingClientRect();
    el.style.setProperty('--mx', `${event.clientX - rect.left}px`);
    el.style.setProperty('--my', `${event.clientY - rect.top}px`);
  };
}
