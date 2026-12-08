import { SEVERITY_STYLE } from '../models/severity-style';
import type { Severity } from '../models/vulnerability.model';
import { SEVERITY_LABEL } from '../models/vulnerability.model';

// Insignia de severidad. Lleva siempre el texto, no solo el color (WCAG 1.4.1).
export function SeverityBadge({ severity, score }: { severity: Severity; score?: number }): React.JSX.Element {
  const style = SEVERITY_STYLE[severity];
  return (
    <span
      className={`inline-flex items-center gap-1.5 rounded-full border bg-black/40 px-3 py-1 font-mono text-xs font-bold ${style.text} ${style.border}`}
    >
      <span className="h-1.5 w-1.5 animate-glow-pulse rounded-full bg-current" aria-hidden="true" />
      {SEVERITY_LABEL[severity].toUpperCase()}
      {score !== undefined && ` · ${score.toFixed(1)}`}
    </span>
  );
}
