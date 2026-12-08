/** @type {import('tailwindcss').Config} */
export default {
  content: ['./index.html', './src/**/*.{ts,tsx}'],
  // Ionic ya trae su propio "reset" de estilos: se desactiva el de Tailwind para que no choquen.
  corePlugins: { preflight: false },
  theme: {
    extend: {
      colors: {
        cyber: {
          bg: '#050810',
          panel: '#0b1324',
          line: '#1c2b45',
          cyan: '#22d3ee',
          green: '#34d399',
          text: '#e2e8f0',
          muted: '#94a3b8',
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
        'fade-up': { '0%': { opacity: '0', transform: 'translateY(12px)' }, '100%': { opacity: '1', transform: 'none' } },
        'grid-move': { '0%': { backgroundPosition: '0 0' }, '100%': { backgroundPosition: '48px 48px' } },
        scan: { '0%': { transform: 'translateY(-100%)' }, '100%': { transform: 'translateY(100vh)' } },
        'glow-pulse': { '0%,100%': { opacity: '0.55' }, '50%': { opacity: '1' } },
        blink: { '0%,100%': { opacity: '1' }, '50%': { opacity: '0' } },
        'draw-stroke': { '0%': { strokeDashoffset: '240' }, '100%': { strokeDashoffset: '0' } },
      },
      animation: {
        'fade-up': 'fade-up 500ms ease-out both',
        'grid-move': 'grid-move 6s linear infinite',
        scan: 'scan 7s linear infinite',
        'glow-pulse': 'glow-pulse 2.4s ease-in-out infinite',
        blink: 'blink 1s step-end infinite',
        'draw-stroke': 'draw-stroke 1.6s ease-out both',
      },
    },
  },
  plugins: [],
};
