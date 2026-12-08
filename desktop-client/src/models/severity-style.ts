import type { Severity } from './vulnerability.model';

// Clases de Tailwind por severidad (color del texto, del borde y del brillo).
export const SEVERITY_STYLE: Record<Severity, { text: string; border: string; glow: string }> = {
  CRITICAL: {
    text: 'text-sev-critical',
    border: 'border-sev-critical/60',
    glow: 'shadow-[0_0_24px_-6px_rgba(255,77,109,0.7)]',
  },
  HIGH: { text: 'text-sev-high', border: 'border-sev-high/60', glow: 'shadow-[0_0_24px_-6px_rgba(255,140,66,0.6)]' },
  MEDIUM: {
    text: 'text-sev-medium',
    border: 'border-sev-medium/50',
    glow: 'shadow-[0_0_24px_-8px_rgba(250,204,21,0.5)]',
  },
  LOW: { text: 'text-sev-low', border: 'border-sev-low/50', glow: 'shadow-[0_0_24px_-8px_rgba(56,189,248,0.5)]' },
  NONE: { text: 'text-sev-none', border: 'border-cyber-line', glow: '' },
};
