import { IonIcon } from '@ionic/react';
import { addCircleOutline, arrowBackOutline, gridOutline, logOutOutline, shieldCheckmarkOutline } from 'ionicons/icons';
import type { ReactNode } from 'react';
import { NavLink, useNavigate } from 'react-router-dom';

import { useAuth } from '../context/auth-context';

import { BrandMark } from './BrandMark';

// Esqueleto de todas las pantallas privadas (≈ el layout con <router-outlet> de Angular).
// Escritorio: barra lateral fija + contenido a todo el ancho. Móvil: cabecera compacta + navegación inferior.
interface Props {
  title: string;
  subtitle?: string;
  onBack?: () => void;
  actions?: ReactNode;
  children: ReactNode;
}

const navClass = ({ isActive }: { isActive: boolean }): string =>
  `flex items-center gap-3 rounded-xl px-3 py-2.5 text-sm font-medium no-underline transition-all ${
    isActive
      ? 'bg-gradient-to-r from-cyber-cyan/20 to-transparent text-cyber-cyan shadow-[inset_3px_0_0_#22d3ee]'
      : 'text-cyber-muted hover:bg-white/5 hover:text-cyber-text'
  }`;

export function AppShell({ title, subtitle, onBack, actions, children }: Props): React.JSX.Element {
  const { session, logout, hasRole } = useAuth();
  const navigate = useNavigate();
  const canEdit = hasRole('ADMIN', 'ANALYST');
  const initial = session?.username.charAt(0).toUpperCase() ?? '?';

  return (
    <div className="flex min-h-full w-full">
      {/* Barra lateral (solo pantallas grandes) */}
      <aside className="fixed inset-y-0 left-0 z-20 hidden w-64 flex-col border-r border-cyber-line/70 bg-cyber-panel/60 p-5 backdrop-blur-xl lg:flex">
        <div className="group flex items-center gap-3">
          <BrandMark size={40} />
          <div>
            <p className="m-0 font-bold tracking-wide text-cyber-text">VulnFollowUp</p>
            <p className="m-0 font-mono text-[0.65rem] uppercase tracking-[0.25em] text-cyber-cyan">Vulnerabilidades</p>
          </div>
        </div>

        <nav aria-label="Principal" className="mt-10 flex flex-col gap-1">
          <p className="mb-2 px-3 font-mono text-[0.65rem] uppercase tracking-[0.25em] text-cyber-muted/70">Menú</p>
          <NavLink to="/vulnerabilities" end className={navClass}>
            <IonIcon icon={gridOutline} aria-hidden="true" /> Panel
          </NavLink>
          {canEdit && (
            <NavLink to="/vulnerabilities/new" className={navClass}>
              <IonIcon icon={addCircleOutline} aria-hidden="true" /> Nueva vulnerabilidad
            </NavLink>
          )}
        </nav>

        <div className="glass mt-8 p-4">
          <p className="m-0 flex items-center gap-2 font-mono text-xs text-cyber-green">
            <span className="h-2 w-2 animate-glow-pulse rounded-full bg-cyber-green" aria-hidden="true" />
            Sistema operativo
          </p>
          <p className="m-0 mt-1 text-xs text-cyber-muted">Conexión cifrada · sesión JWT</p>
        </div>

        {session && (
          <div className="mt-auto flex items-center gap-3 rounded-xl border border-cyber-line/70 p-3">
            <span className="grid h-10 w-10 shrink-0 place-items-center rounded-full bg-gradient-to-br from-cyber-cyan to-cyber-green font-bold text-cyber-bg">
              {initial}
            </span>
            <div className="min-w-0 flex-1">
              <p className="m-0 truncate text-sm font-semibold text-cyber-text">{session.username}</p>
              <p className="m-0 font-mono text-[0.65rem] uppercase tracking-widest text-cyber-cyan">{session.role}</p>
            </div>
            <button
              type="button"
              onClick={logout}
              aria-label="Cerrar sesión"
              className="grid h-9 w-9 cursor-pointer place-items-center rounded-lg border-0 bg-transparent text-cyber-muted hover:bg-sev-critical/15 hover:text-sev-critical"
            >
              <IonIcon icon={logOutOutline} aria-hidden="true" />
            </button>
          </div>
        )}
      </aside>

      {/* Zona de contenido: ocupa todo lo que deja la barra lateral */}
      <div className="flex min-h-full w-full min-w-0 flex-col lg:pl-64">
        <header className="sticky top-0 z-10 flex items-center justify-between gap-3 border-b border-cyber-line/70 bg-cyber-bg/70 px-4 py-3 backdrop-blur-xl sm:px-6 lg:px-10 lg:py-5">
          <div className="flex min-w-0 items-center gap-3">
            {onBack ? (
              <button
                type="button"
                onClick={onBack}
                aria-label="Volver"
                className="grid h-10 w-10 shrink-0 cursor-pointer place-items-center rounded-xl border border-cyber-line bg-transparent text-cyber-text transition-colors hover:border-cyber-cyan hover:text-cyber-cyan"
              >
                <IonIcon icon={arrowBackOutline} aria-hidden="true" />
              </button>
            ) : (
              <span className="lg:hidden">
                <BrandMark size={34} />
              </span>
            )}
            <div className="min-w-0">
              {subtitle && (
                <p className="m-0 truncate font-mono text-[0.65rem] uppercase tracking-[0.25em] text-cyber-cyan">
                  {subtitle}
                </p>
              )}
              <h1 className="m-0 truncate text-lg font-bold text-cyber-text sm:text-2xl">{title}</h1>
            </div>
          </div>
          <div className="flex items-center gap-2">
            {actions}
            <button
              type="button"
              onClick={logout}
              aria-label="Cerrar sesión"
              className="grid h-10 w-10 cursor-pointer place-items-center rounded-xl border border-cyber-line bg-transparent text-cyber-muted hover:border-sev-critical hover:text-sev-critical lg:hidden"
            >
              <IonIcon icon={logOutOutline} aria-hidden="true" />
            </button>
          </div>
        </header>

        <main className="w-full flex-1 px-4 pb-28 pt-5 sm:px-6 lg:px-10 lg:pb-10 lg:pt-8">{children}</main>
      </div>

      {/* Navegación inferior (solo móvil/tablet) */}
      <nav
        aria-label="Navegación inferior"
        className="fixed inset-x-0 bottom-0 z-20 flex items-center justify-around border-t border-cyber-line/70 bg-cyber-panel/85 px-2 pb-[max(0.5rem,env(safe-area-inset-bottom))] pt-2 backdrop-blur-xl lg:hidden"
      >
        <NavLink
          to="/vulnerabilities"
          end
          className={({ isActive }) =>
            `flex flex-col items-center gap-0.5 px-4 py-1 text-[0.7rem] no-underline ${isActive ? 'text-cyber-cyan' : 'text-cyber-muted'}`
          }
        >
          <IonIcon icon={gridOutline} className="text-xl" aria-hidden="true" />
          Panel
        </NavLink>
        {canEdit && (
          <button
            type="button"
            onClick={() => navigate('/vulnerabilities/new')}
            aria-label="Nueva vulnerabilidad"
            className="-mt-8 grid h-14 w-14 cursor-pointer place-items-center rounded-2xl border-4 border-cyber-bg bg-gradient-to-br from-cyber-cyan to-cyber-green text-2xl text-cyber-bg shadow-[0_0_30px_-4px_rgba(34,211,238,0.8)]"
          >
            <IonIcon icon={addCircleOutline} aria-hidden="true" />
          </button>
        )}
        <span className="flex flex-col items-center gap-0.5 px-4 py-1 text-[0.7rem] text-cyber-muted">
          <IonIcon icon={shieldCheckmarkOutline} className="text-xl text-cyber-green" aria-hidden="true" />
          {session?.role ?? ''}
        </span>
      </nav>
    </div>
  );
}
