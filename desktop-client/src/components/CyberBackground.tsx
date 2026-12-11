import { useEffect, useRef } from 'react';

import { useReducedMotion } from '../hooks/useReducedMotion';

// Fondo interactivo de toda la app, pintado en un <canvas>:
// - Una malla de puntos que ondula despacio, como una tela movida por el viento.
// - Los puntos se apartan del ratón y vuelven a su sitio con un pequeño rebote (un muelle).
// - Al hacer clic sale una onda que empuja los puntos hacia fuera.
// - Unos pocos puntos son de color: "nodos vulnerables" que laten.
// Es decorativo: aria-hidden y sin eventos propios (escucha el ratón en la ventana).

const GAP = 30; // separación entre puntos (px)
const RADIUS = 170; // alcance del ratón (px)
const PUSH = 28; // cuánto se aparta un punto pegado al ratón (px)
const VULN_COLORS = ['255,77,109', '255,140,66', '250,204,21']; // crítica, alta, media

interface Dot {
  x: number;
  y: number;
  ox: number; // desplazamiento actual
  oy: number;
  vx: number; // velocidad del muelle
  vy: number;
  color: string | null; // null = punto normal (blanco)
}

interface Ripple {
  x: number;
  y: number;
  start: number;
}

function buildDots(width: number, height: number): Dot[] {
  const dots: Dot[] = [];
  let seed = 7;
  const rand = (): number => {
    seed = (seed * 16807) % 2147483647;
    return seed / 2147483647;
  };
  for (let y = GAP / 2; y < height + GAP; y += GAP) {
    for (let x = GAP / 2; x < width + GAP; x += GAP) {
      const vulnerable = rand() < 0.012;
      dots.push({
        x,
        y,
        ox: 0,
        oy: 0,
        vx: 0,
        vy: 0,
        color: vulnerable ? VULN_COLORS[Math.floor(rand() * VULN_COLORS.length)] : null,
      });
    }
  }
  return dots;
}

export function CyberBackground(): React.JSX.Element {
  const canvasRef = useRef<HTMLCanvasElement>(null);
  const reduced = useReducedMotion();

  useEffect(() => {
    const canvas = canvasRef.current;
    const ctx = canvas?.getContext('2d');
    if (!canvas || !ctx) return;

    let dots: Dot[] = [];
    let width = 0;
    let height = 0;
    let frame = 0;
    const pointer = { x: -9999, y: -9999, active: false };
    const ripples: Ripple[] = [];

    const resize = (): void => {
      const dpr = Math.min(window.devicePixelRatio || 1, 2);
      width = window.innerWidth;
      height = window.innerHeight;
      canvas.width = width * dpr;
      canvas.height = height * dpr;
      canvas.style.width = `${width}px`;
      canvas.style.height = `${height}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
      dots = buildDots(width, height);
    };

    const draw = (now: number): void => {
      const t = now / 1000;
      ctx.clearRect(0, 0, width, height);

      for (const d of dots) {
        // 1. Onda lenta de fondo: "altura" de la tela en este punto (-1 a 1)
        const wave = Math.sin(d.x * 0.011 + t * 0.55) * Math.cos(d.y * 0.013 - t * 0.35);

        // 2. Hacia dónde quiere ir el punto: lejos del ratón y de las ondas de clic
        let tx = 0;
        let ty = wave * 5;
        let glow = 0;
        if (pointer.active) {
          const dx = d.x - pointer.x;
          const dy = d.y - pointer.y;
          const dist = Math.hypot(dx, dy);
          if (dist < RADIUS && dist > 0.1) {
            const force = (1 - dist / RADIUS) ** 2;
            tx += (dx / dist) * force * PUSH;
            ty += (dy / dist) * force * PUSH;
            glow = force;
          }
        }
        for (const r of ripples) {
          const age = t - r.start;
          const ringRadius = age * 520;
          const dx = d.x - r.x;
          const dy = d.y - r.y;
          const dist = Math.hypot(dx, dy) || 1;
          const band = Math.abs(dist - ringRadius);
          if (band < 60) {
            const strength = (1 - band / 60) * Math.max(0, 1 - age / 1.4) * 22;
            tx += (dx / dist) * strength;
            ty += (dy / dist) * strength;
            glow = Math.max(glow, strength / 22);
          }
        }

        // 3. Muelle: el punto acelera hacia su objetivo y frena poco a poco (de ahí el rebote)
        d.vx = (d.vx + (tx - d.ox) * 0.07) * 0.84;
        d.vy = (d.vy + (ty - d.oy) * 0.07) * 0.84;
        d.ox += d.vx;
        d.oy += d.vy;

        // 4. Dibujo: más grande y más brillante en las crestas de la onda y cerca del ratón
        const base = 0.1 + (wave + 1) * 0.07;
        if (d.color) {
          const pulse = 0.55 + Math.sin(t * 2.2 + d.x) * 0.35;
          ctx.fillStyle = `rgba(${d.color},${Math.min(1, pulse + glow * 0.4)})`;
          ctx.beginPath();
          ctx.arc(d.x + d.ox, d.y + d.oy, 1.8 + glow * 1.6, 0, Math.PI * 2);
          ctx.fill();
        } else {
          ctx.fillStyle = `rgba(255,255,255,${Math.min(0.9, base + glow * 0.7)})`;
          ctx.beginPath();
          ctx.arc(d.x + d.ox, d.y + d.oy, 1 + (wave + 1) * 0.25 + glow * 1.4, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      // Se borran las ondas de clic que ya han terminado
      while (ripples.length && t - ripples[0].start > 1.6) ripples.shift();
      frame = requestAnimationFrame(draw);
    };

    const onMove = (e: PointerEvent): void => {
      pointer.x = e.clientX;
      pointer.y = e.clientY;
      pointer.active = true;
    };
    const onLeave = (): void => {
      pointer.active = false;
    };
    const onDown = (e: PointerEvent): void => {
      ripples.push({ x: e.clientX, y: e.clientY, start: performance.now() / 1000 });
    };
    // Si la pestaña no se ve, se para la animación (no gasta batería ni CPU)
    const onVisibility = (): void => {
      cancelAnimationFrame(frame);
      if (!document.hidden) frame = requestAnimationFrame(draw);
    };

    resize();
    if (reduced) {
      draw(0); // una sola imagen fija
      cancelAnimationFrame(frame);
      window.addEventListener('resize', resize);
      return () => window.removeEventListener('resize', resize);
    }

    frame = requestAnimationFrame(draw);
    window.addEventListener('resize', resize);
    window.addEventListener('pointermove', onMove);
    window.addEventListener('pointerdown', onDown);
    document.documentElement.addEventListener('pointerleave', onLeave);
    document.addEventListener('visibilitychange', onVisibility);
    return () => {
      cancelAnimationFrame(frame);
      window.removeEventListener('resize', resize);
      window.removeEventListener('pointermove', onMove);
      window.removeEventListener('pointerdown', onDown);
      document.documentElement.removeEventListener('pointerleave', onLeave);
      document.removeEventListener('visibilitychange', onVisibility);
    };
  }, [reduced]);

  return (
    <div aria-hidden="true" className="pointer-events-none fixed inset-0 -z-10 overflow-hidden bg-cyber-bg">
      <canvas
        ref={canvasRef}
        className="absolute inset-0"
        style={{ maskImage: 'radial-gradient(ellipse at 50% 45%, black 35%, transparent 90%)' }}
      />
      <div className="absolute left-[calc(50%-30rem)] top-[-22rem] h-[40rem] w-[60rem] animate-drift rounded-full bg-white/[0.03] blur-3xl" />
    </div>
  );
}
