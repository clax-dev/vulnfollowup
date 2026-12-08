import type { Severity } from '../models/vulnerability.model';
import { SEVERITY_LABEL } from '../models/vulnerability.model';

const COLOR: Record<Severity, string> = {
  CRITICAL: '#ff4d6d',
  HIGH: '#ff8c42',
  MEDIUM: '#facc15',
  LOW: '#38bdf8',
  NONE: '#94a3b8',
};

// Medidor circular de la puntuación CVSS (0-10): el arco se rellena con una transición.
export function CvssGauge({ score, severity }: { score: number; severity: Severity }): React.JSX.Element {
  const radius = 52;
  const circumference = 2 * Math.PI * radius;
  const offset = circumference * (1 - score / 10);
  return (
    <div
      className="relative h-40 w-40"
      role="img"
      aria-label={`Puntuación CVSS ${score.toFixed(1)}, severidad ${SEVERITY_LABEL[severity]}`}
    >
      <svg viewBox="0 0 120 120" className="h-full w-full -rotate-90">
        <circle cx="60" cy="60" r={radius} fill="none" stroke="#1c2b45" strokeWidth="10" />
        <circle
          cx="60"
          cy="60"
          r={radius}
          fill="none"
          stroke={COLOR[severity]}
          strokeWidth="10"
          strokeLinecap="round"
          strokeDasharray={circumference}
          strokeDashoffset={offset}
          style={{ transition: 'stroke-dashoffset 1.2s ease-out', filter: `drop-shadow(0 0 6px ${COLOR[severity]})` }}
        />
      </svg>
      <div className="absolute inset-0 flex flex-col items-center justify-center" aria-hidden="true">
        <span className="font-mono text-4xl font-bold" style={{ color: COLOR[severity] }}>
          {score.toFixed(1)}
        </span>
        <span className="text-xs uppercase tracking-widest text-cyber-muted">{SEVERITY_LABEL[severity]}</span>
      </div>
    </div>
  );
}
