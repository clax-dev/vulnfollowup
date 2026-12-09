import { useMemo, useState } from 'react';

import type { Severity } from '../models/vulnerability.model';
import { SEVERITY_LABEL } from '../models/vulnerability.model';

// Mapa de riesgo de ejemplo para el login: cada casilla es una vulnerabilidad de un activo, coloreada
// por severidad. Al pasar el ratón por una casilla se ve su detalle; al pasarlo por la leyenda se
// resaltan solo las de esa severidad. Los datos son inventados (generados siempre igual con una semilla).

interface Cell {
  id: string;
  severity: Severity;
  score: number;
  asset: string;
}

const COLUMNS = 16;
const ROWS = 7;
const ASSETS = ['web-01', 'api-gateway', 'vpn-edge', 'db-clientes', 'erp', 'correo', 'portal-rrhh', 'backup-nas'];
const ORDER: Severity[] = ['CRITICAL', 'HIGH', 'MEDIUM', 'LOW'];

const CELL_COLOR: Record<Severity, string> = {
  CRITICAL: 'bg-sev-critical',
  HIGH: 'bg-sev-high',
  MEDIUM: 'bg-sev-medium',
  LOW: 'bg-sev-low',
  NONE: 'bg-white/[0.06]',
};

// Generador pseudoaleatorio con semilla: el mapa sale igual en cada carga.
function seeded(seed: number): () => number {
  let s = seed;
  return () => {
    s = (s * 1664525 + 1013904223) % 4294967296;
    return s / 4294967296;
  };
}

function buildCells(): Cell[] {
  const rand = seeded(2026);
  return Array.from({ length: COLUMNS * ROWS }, (_, i) => {
    const r = rand();
    const [severity, min, max]: [Severity, number, number] =
      r < 0.05
        ? ['CRITICAL', 9, 10]
        : r < 0.14
          ? ['HIGH', 7, 8.9]
          : r < 0.3
            ? ['MEDIUM', 4, 6.9]
            : r < 0.46
              ? ['LOW', 0.1, 3.9]
              : ['NONE', 0, 0];
    return {
      id: `CVE-2026-${String(1000 + Math.floor(rand() * 8999))}`,
      severity,
      score: Math.round((min + rand() * (max - min)) * 10) / 10,
      asset: ASSETS[i % ASSETS.length],
    };
  });
}

// Se calcula una sola vez al cargar el módulo: los datos de ejemplo no cambian.
const CELLS = buildCells();

export function VulnMatrix(): React.JSX.Element {
  const cells = CELLS;
  const [hovered, setHovered] = useState<Cell | null>(null);
  const [focus, setFocus] = useState<Severity | null>(null);

  const counts = useMemo(() => {
    const result: Record<Severity, number> = { CRITICAL: 0, HIGH: 0, MEDIUM: 0, LOW: 0, NONE: 0 };
    cells.forEach((c) => (result[c.severity] += 1));
    return result;
  }, [cells]);

  return (
    <div className="w-full">
      <div className="mb-3 flex items-center justify-between text-xs text-cyber-muted">
        <span>Mapa de riesgo</span>
        <span className="font-mono">datos de ejemplo</span>
      </div>

      <div
        role="img"
        aria-label={`Mapa de riesgo de ejemplo: ${counts.CRITICAL} críticas, ${counts.HIGH} altas, ${counts.MEDIUM} medias y ${counts.LOW} bajas`}
        className="grid gap-1.5"
        style={{ gridTemplateColumns: `repeat(${COLUMNS}, minmax(0, 1fr))` }}
        onMouseLeave={() => setHovered(null)}
      >
        {cells.map((c, i) => {
          const dimmed = focus !== null && c.severity !== focus;
          return (
            <span
              key={i}
              onMouseEnter={() => setHovered(c)}
              className={`aspect-square rounded-[4px] transition-all duration-200 ease-out hover:z-10 hover:scale-150 hover:ring-2 hover:ring-white/80 ${CELL_COLOR[c.severity]} ${
                dimmed ? 'opacity-10' : c.severity === 'NONE' ? 'opacity-100' : 'opacity-80 hover:opacity-100'
              } ${c.severity === 'CRITICAL' && !dimmed ? 'animate-glow-pulse' : ''}`}
              style={{ animationDelay: `${(i % 7) * 300}ms` }}
            />
          );
        })}
      </div>

      {/* Detalle de la casilla bajo el ratón (altura fija para que no salte el diseño) */}
      <div className="mt-4 flex h-6 items-center gap-3 font-mono text-xs" aria-hidden="true">
        {hovered && hovered.severity !== 'NONE' ? (
          <>
            <span className={`h-2 w-2 rounded-full ${CELL_COLOR[hovered.severity]}`} />
            <span className="text-cyber-text">{hovered.id}</span>
            <span className="text-cyber-muted">
              {SEVERITY_LABEL[hovered.severity]} · {hovered.score.toFixed(1)} · {hovered.asset}
            </span>
          </>
        ) : hovered ? (
          <span className="text-cyber-muted">{hovered.asset} · sin vulnerabilidades abiertas</span>
        ) : (
          <span className="text-cyber-muted/70">Pasa el ratón por el mapa</span>
        )}
      </div>

      <ul className="m-0 mt-3 flex list-none flex-wrap gap-2 p-0">
        {ORDER.map((s) => (
          <li key={s}>
            <button
              type="button"
              onMouseEnter={() => setFocus(s)}
              onMouseLeave={() => setFocus(null)}
              onFocus={() => setFocus(s)}
              onBlur={() => setFocus(null)}
              aria-label={`Resaltar vulnerabilidades ${SEVERITY_LABEL[s].toLowerCase()}s del mapa`}
              className={`inline-flex cursor-default items-center gap-2 rounded-full border px-3 py-1 text-xs transition-colors ${
                focus === s
                  ? 'border-white/30 bg-white/[0.06] text-cyber-text'
                  : 'border-white/10 bg-transparent text-cyber-muted'
              }`}
            >
              <span className={`h-2 w-2 rounded-full ${CELL_COLOR[s]}`} aria-hidden="true" />
              {SEVERITY_LABEL[s]}
              <span className="font-mono text-cyber-text">{counts[s]}</span>
            </button>
          </li>
        ))}
      </ul>
    </div>
  );
}
