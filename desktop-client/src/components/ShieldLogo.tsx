// Logo: escudo que se "dibuja" al cargar (trazo SVG animado) con una marca de verificación.
export function ShieldLogo({ size = 56 }: { size?: number }): React.JSX.Element {
  return (
    <svg
      width={size}
      height={size}
      viewBox="0 0 64 64"
      aria-hidden="true"
      className="drop-shadow-[0_0_12px_rgba(34,211,238,0.6)]"
    >
      <path
        d="M32 4 L54 12 V30 C54 44 44 55 32 60 C20 55 10 44 10 30 V12 Z"
        fill="rgba(34,211,238,0.08)"
        stroke="#22d3ee"
        strokeWidth="3"
        strokeLinejoin="round"
        strokeDasharray="240"
        className="animate-draw-stroke"
      />
      <path
        d="M22 32 L29 39 L43 25"
        fill="none"
        stroke="#34d399"
        strokeWidth="4"
        strokeLinecap="round"
        strokeLinejoin="round"
        strokeDasharray="240"
        className="animate-draw-stroke [animation-delay:700ms]"
      />
    </svg>
  );
}
