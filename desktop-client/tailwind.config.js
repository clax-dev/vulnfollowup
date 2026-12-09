/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  // Ionic ya trae su propio "reset" de estilos: se desactiva el de Tailwind para que no choquen.
  corePlugins: { preflight: false },
  theme: {
    extend: {
      colors: {
        cyber: {
          bg: '#050505',
          panel: '#0e0e10',
          line: '#232326',
          accent: '#fafafa',
          green: '#34d399',
          text: '#fafafa',
          muted: '#a1a1aa',
        },
        sev: {
          critical: '#ff4d6d',
          high: '#ff8c42',
          medium: '#facc15',
          low: '#38bdf8',
          none: '#94a3b8',
        },
      },
      fontFamily: {
        mono: ['"JetBrains Mono"', '"Fira Code"', 'Consolas', 'monospace'],
      },
      keyframes: {
        'fade-up': {
          '0%': { opacity: '0', transform: 'translateY(12px)' },
          '100%': { opacity: '1', transform: 'none' },
        },
        'glow-pulse': { '0%,100%': { opacity: '0.55' }, '50%': { opacity: '1' } },
        drift: {
          '0%,100%': { transform: 'translate(0, 0) scale(1)' },
          '50%': { transform: 'translate(60px, 40px) scale(1.08)' },
        },
      },
      animation: {
        'fade-up': 'fade-up 500ms ease-out both',
        'glow-pulse': 'glow-pulse 2.4s ease-in-out infinite',
        drift: 'drift 18s ease-in-out infinite',
      },
    },
  },
  plugins: [],
};
