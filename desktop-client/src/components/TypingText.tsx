import { useEffect, useState } from 'react';

import { useReducedMotion } from '../hooks/useReducedMotion';

// Escribe el texto letra a letra, como en una terminal. Con "reducir movimiento" se muestra entero.
export function TypingText({ text, speed = 45 }: { text: string; speed?: number }): React.JSX.Element {
  const reduced = useReducedMotion();
  const [count, setCount] = useState(0);

  useEffect(() => {
    if (reduced) return;
    const timer = setInterval(() => {
      setCount((c) => {
        if (c >= text.length) {
          clearInterval(timer);
          return c;
        }
        return c + 1;
      });
    }, speed);
    return () => clearInterval(timer); // limpieza: sin ella el intervalo seguiría vivo al salir
  }, [text, speed, reduced]);

  const shown = reduced ? text : text.slice(0, count);
  return (
    <span className="font-mono" aria-label={text}>
      <span aria-hidden="true">{shown}</span>
      <span aria-hidden="true" className="ml-0.5 inline-block w-2 animate-blink text-cyber-cyan">
        ▌
      </span>
    </span>
  );
}
