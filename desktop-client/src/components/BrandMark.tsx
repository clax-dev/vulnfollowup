import { useId } from 'react';

// Marca de VulnFollowUp: una "V" geométrica dentro de un cuadrado redondeado.
// Al pasar el ratón por encima de un contenedor con la clase "group", la marca gira un poco.
export function BrandMark({ size = 40 }: { size?: number }): React.JSX.Element {
  // Id único por cada logo: si dos logos comparten id y uno está oculto, el otro se queda sin degradado.
  const gradientId = useId();
  const fill = `url(#${gradientId})`;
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
          <stop offset="0" stopColor="#22d3ee" />
          <stop offset="1" stopColor="#34d399" />
        </linearGradient>
      </defs>
      <rect
        x="1"
        y="1"
        width="38"
        height="38"
        rx="11"
        fill={fill}
        fillOpacity="0.12"
        stroke={fill}
        strokeOpacity="0.6"
      />
      <path
        d="M11 12 L20 29 L29 12"
        fill="none"
        stroke={fill}
        strokeWidth="3.2"
        strokeLinecap="round"
        strokeLinejoin="round"
      />
      <circle cx="20" cy="12" r="2.4" fill="#34d399" />
    </svg>
  );
}
