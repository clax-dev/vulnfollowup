import { useSyncExternalStore } from 'react';

// true si el usuario tiene activado "reducir movimiento" en su sistema (accesibilidad).
// useSyncExternalStore escucha un valor de fuera de React (aquí, una media query del navegador).
const QUERY = '(prefers-reduced-motion: reduce)';

function subscribe(onChange: () => void): () => void {
  const media = window.matchMedia(QUERY);
  media.addEventListener('change', onChange);
  return () => media.removeEventListener('change', onChange);
}

export function useReducedMotion(): boolean {
  return useSyncExternalStore(
    subscribe,
    () => window.matchMedia(QUERY).matches,
    () => false,
  );
}
