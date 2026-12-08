// Fondo animado: cuadrícula que se desplaza, dos halos de luz y una línea de escaneo, como un radar.
// Es decorativo: aria-hidden para que los lectores de pantalla lo ignoren.
export function CyberBackground(): React.JSX.Element {
  return (
    <div aria-hidden="true" className="pointer-events-none fixed inset-0 -z-10 overflow-hidden bg-cyber-bg">
      <div
        className="absolute inset-0 animate-grid-move opacity-40"
        style={{
          backgroundImage:
            'linear-gradient(rgba(34,211,238,0.08) 1px, transparent 1px), linear-gradient(90deg, rgba(34,211,238,0.08) 1px, transparent 1px)',
          backgroundSize: '48px 48px',
        }}
      />
      <div className="absolute -left-32 -top-32 h-96 w-96 animate-glow-pulse rounded-full bg-cyber-cyan/20 blur-3xl" />
      <div className="absolute -bottom-40 -right-24 h-[28rem] w-[28rem] animate-glow-pulse rounded-full bg-cyber-green/10 blur-3xl" />
      <div className="absolute inset-x-0 top-0 h-24 animate-scan bg-gradient-to-b from-transparent via-cyber-cyan/10 to-transparent" />
    </div>
  );
}
