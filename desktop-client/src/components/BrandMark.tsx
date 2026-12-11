import { useId } from 'react';

// Marca de VulnFollowUp: una "V" blanca con un punto rojo (una vulnerabilidad detectada).
// Al pasar el ratón por encima de un contenedor con la clase "group", la marca gira un poco.
export function BrandMark({ size = 40 }: { size?: number }): React.JSX.Element {
  // Id único por cada logo: si dos logos comparten id y uno está oculto, el otro se queda sin degradado.
  const gradientId = useId();
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 40 40"
      aria-hidden="true"
      className="shrink-0 transition-transform duration-500 ease-out group-hover:-rotate-6 group-hover:scale-105"
    >
      <defs>
        <linearGradient id={gradientId} x1="0" y1="0" x2="1" y2="1">
          <stop offset="0" stopColor="#ffffff" />
          <stop offset="1" stopColor="#a1a1aa" />
        </linearGradient>
      </defs>
      <rect x="1" y="1" width="38" height="38" rx="11" fill="#0e0e10" stroke="#ffffff" strokeOpacity="0.14" />
      <path
        d="M11 12 L20 29 L29 12"
        fill="none"
        stroke={`url(#${gradientId})`}
        strokeWidth="3.2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <circle cx="20" cy="12" r="2.6" fill="#ff4d6d" className="animate-glow-pulse" />
    </svg>
  );
}
