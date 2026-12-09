import { useEffect, useState } from 'react';

// Devuelve el valor solo cuando lleva "delay" ms sin cambiar (equivale a debounceTime de RxJS).
// La limpieza cancela el temporizador anterior: sin ella, cada tecla dejaría uno vivo.
export function useDebouncedValue<T>(value: T, delay = 300): T {
  const [debounced, setDebounced] = useState(value);
  useEffect(() => {
    const timer = setTimeout(() => setDebounced(value), delay);
    return () => clearTimeout(timer);
  }, [value, delay]);
  return debounced;
}
