import { IonContent, IonIcon, IonInput, IonInputPasswordToggle, IonPage, IonSpinner } from '@ionic/react';
import {
  arrowForwardOutline,
  gitBranchOutline,
  lockClosedOutline,
  peopleOutline,
  speedometerOutline,
} from 'ionicons/icons';
import { useState } from 'react';
import type { FormEvent } from 'react';
import { Navigate, useNavigate, useSearchParams } from 'react-router-dom';

import { BrandMark } from '../components/BrandMark';
import { useAuth } from '../context/auth-context';
import { useSpotlight } from '../hooks/useSpotlight';
import { ApiError } from '../services/api';

const FEATURES = [
  {
    icon: speedometerOutline,
    title: 'Prioridad por CVSS',
    text: 'Cada vulnerabilidad con su puntuación y su severidad.',
  },
  { icon: gitBranchOutline, title: 'Ciclo de vida auditado', text: 'De abierta a cerrada, con rastro de cada cambio.' },
  {
    icon: peopleOutline,
    title: 'Acceso por roles',
    text: 'Administrador, analista y lector, cada uno con sus permisos.',
  },
];

export default function LoginPage(): React.JSX.Element {
  const { session, login } = useAuth();
  const navigate = useNavigate();
  const [params] = useSearchParams();
  // Solo rutas internas: evita que un enlace manipulado te mande a otra web (open redirect).
  const rawReturn = params.get('returnUrl') ?? '/vulnerabilities';
  const returnUrl = rawReturn.startsWith('/') && !rawReturn.startsWith('//') ? rawReturn : '/vulnerabilities';

  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [error, setError] = useState<string | null>(null);
  const [loading, setLoading] = useState(false);
  const spotlight = useSpotlight();

  if (session) return <Navigate to={returnUrl} replace />;

  async function handleSubmit(event: FormEvent): Promise<void> {
    event.preventDefault();
    setError(null);
    setLoading(true);
    try {
      await login(username.trim(), password);
      navigate(returnUrl, { replace: true }); // vuelve a la pantalla que se intentaba abrir
    } catch (e) {
      setError(
        e instanceof ApiError && e.status === 401
          ? 'Usuario o contraseña incorrectos'
          : 'No se puede conectar con el servidor',
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <IonPage>
      <IonContent>
        <main className="grid min-h-full w-full lg:grid-cols-2">
          {/* Presentación (solo escritorio) */}
          <section className="hidden flex-col justify-between p-12 lg:flex xl:p-16">
            <div className="group flex w-fit items-center gap-3">
              <BrandMark size={40} />
              <span className="text-lg font-semibold tracking-tight text-cyber-text">VulnFollowUp</span>
            </div>

            <div className="max-w-lg">
              <span className="inline-flex animate-fade-up items-center gap-2 rounded-full border border-white/10 bg-white/[0.03] px-3 py-1 text-xs text-cyber-muted">
                <span className="h-1.5 w-1.5 animate-glow-pulse rounded-full bg-cyber-green" aria-hidden="true" />
                Gestión de vulnerabilidades
              </span>
              <h2 className="m-0 mt-6 animate-fade-up text-5xl font-semibold leading-[1.1] tracking-tight text-cyber-text [animation-delay:80ms]">
                Prioriza lo que{' '}
                <span className="bg-gradient-to-r from-cyber-cyan to-cyber-green bg-clip-text text-transparent">
                  de verdad importa.
                </span>
              </h2>
              <p className="m-0 mt-5 animate-fade-up text-base leading-relaxed text-cyber-muted [animation-delay:160ms]">
                Registra, valora y sigue cada vulnerabilidad hasta su cierre, en un único panel para todo el equipo.
              </p>

              <ul className="m-0 mt-10 flex list-none flex-col gap-3 p-0">
                {FEATURES.map((f, i) => (
                  <li
                    key={f.title}
                    className="group flex animate-fade-up cursor-default items-center gap-4 rounded-2xl border border-transparent p-3 transition-all duration-300 hover:translate-x-1 hover:border-white/10 hover:bg-white/[0.03]"
                    style={{ animationDelay: `${240 + i * 80}ms` }}
                  >
                    <span className="grid h-11 w-11 shrink-0 place-items-center rounded-xl border border-white/10 bg-white/[0.03] text-xl text-cyber-muted transition-all duration-300 group-hover:-rotate-6 group-hover:border-cyber-cyan/40 group-hover:text-cyber-cyan group-hover:shadow-[0_0_24px_-6px_rgba(34,211,238,0.7)]">
                      <IonIcon icon={f.icon} aria-hidden="true" />
                    </span>
                    <span>
                      <span className="block text-sm font-semibold text-cyber-text">{f.title}</span>
                      <span className="block text-sm text-cyber-muted">{f.text}</span>
                    </span>
                  </li>
                ))}
              </ul>
            </div>

            <p className="m-0 text-xs text-cyber-muted/70">Proyecto intermodular · 2º DAM · Nebrija</p>
          </section>

          {/* Formulario */}
          <section className="flex items-center justify-center px-5 py-10 sm:px-10">
            <form
              onSubmit={handleSubmit}
              onPointerMove={spotlight}
              noValidate
              className="spotlight w-full max-w-[420px] animate-fade-up rounded-3xl border border-white/[0.08] bg-cyber-panel/60 p-7 shadow-2xl shadow-black/40 backdrop-blur-xl transition-colors duration-300 hover:border-white/[0.14] sm:p-10"
            >
              <div className="group mb-8 flex items-center gap-3 lg:hidden">
                <BrandMark size={36} />
                <span className="font-semibold tracking-tight text-cyber-text">VulnFollowUp</span>
              </div>

              <h1 className="m-0 text-2xl font-semibold tracking-tight text-cyber-text">Iniciar sesión</h1>
              <p className="m-0 mt-2 text-sm text-cyber-muted">Accede con tu usuario del equipo.</p>

              <div className="mt-8 flex flex-col gap-4">
                <IonInput
                  label="Usuario"
                  labelPlacement="stacked"
                  fill="outline"
                  autocomplete="username"
                  value={username}
                  onIonInput={(e) => setUsername(e.detail.value ?? '')}
                />
                <IonInput
                  label="Contraseña"
                  labelPlacement="stacked"
                  fill="outline"
                  type="password"
                  autocomplete="current-password"
                  value={password}
                  onIonInput={(e) => setPassword(e.detail.value ?? '')}
                >
                  <IonInputPasswordToggle slot="end" />
                </IonInput>

                {error && (
                  <p
                    role="alert"
                    className="m-0 animate-fade-up rounded-xl border border-sev-critical/40 bg-sev-critical/10 px-3 py-2 text-sm text-sev-critical"
                  >
                    {error}
                  </p>
                )}

                <button
                  type="submit"
                  disabled={loading || !username || !password}
                  className="btn-shine group mt-2 flex h-12 cursor-pointer items-center justify-center gap-2 rounded-xl border-0 bg-gradient-to-r from-cyber-cyan to-cyber-green text-sm font-semibold text-cyber-bg transition-all duration-300 hover:shadow-[0_8px_30px_-8px_rgba(34,211,238,0.8)] active:scale-[0.98] disabled:cursor-not-allowed disabled:opacity-40 disabled:hover:shadow-none"
                >
                  {loading ? (
                    <IonSpinner name="dots" aria-label="Entrando" />
                  ) : (
                    <>
                      Entrar
                      <IonIcon
                        icon={arrowForwardOutline}
                        aria-hidden="true"
                        className="transition-transform duration-300 group-hover:translate-x-1"
                      />
                    </>
                  )}
                </button>
              </div>

              <p className="m-0 mt-8 flex items-center justify-center gap-2 text-xs text-cyber-muted/80">
                <IonIcon icon={lockClosedOutline} aria-hidden="true" />
                Sesión cifrada · caduca en 1 hora
              </p>
            </form>
          </section>
        </main>
      </IonContent>
    </IonPage>
  );
}
