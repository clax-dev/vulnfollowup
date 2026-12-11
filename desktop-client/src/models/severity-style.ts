import type { Severity } from './vulnerability.model';

// Clases de Tailwind por severidad (color del texto, del borde y del brillo al pasar el ratón).
export const SEVERITY_STYLE: Record<Severity, { text: string; border: string; glow: string; bar: string }> = {
  CRITICAL: {
    text: 'text-sev-critical',
    border: 'border-sev-critical/60',
    glow: 'hover:shadow-[0_0_24px_-6px_rgba(255,77,109,0.7)]',
    bar: 'bg-sev-critical',
  },
  HIGH: {
    text: 'text-sev-high',
    border: 'border-sev-high/60',
    glow: 'hover:shadow-[0_0_24px_-6px_rgba(255,140,66,0.6)]',
    bar: 'bg-sev-high',
  },
  MEDIUM: {
    text: 'text-sev-medium',
    border: 'border-sev-medium/50',
    glow: 'hover:shadow-[0_0_24px_-8px_rgba(250,204,21,0.5)]',
    bar: 'bg-sev-medium',
  },
  LOW: {
    text: 'text-sev-low',
    border: 'border-sev-low/50',
    glow: 'hover:shadow-[0_0_24px_-8px_rgba(56,189,248,0.5)]',
    bar: 'bg-sev-low',
  },
  NONE: { text: 'text-sev-none', border: 'border-cyber-line', glow: '', bar: 'bg-white/10' },
};
