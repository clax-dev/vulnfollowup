import { IonContent, IonInput, IonInputPasswordToggle, IonPage, IonSpinner } from '@ionic/react';
import { useState } from 'react';
import type { FormEvent } from 'react';
import { Navigate, useNavigate, useSearchParams } from 'react-router-dom';

import { ShieldLogo } from '../components/ShieldLogo';
import { TypingText } from '../components/TypingText';
import { useAuth } from '../context/auth-context';
import { ApiError } from '../services/api';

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
        {/* Pantalla partida: a la izquierda la "consola" (solo escritorio), a la derecha el formulario */}
        <main className="grid min-h-full w-full lg:grid-cols-[1.15fr_1fr]">
          <section
            aria-hidden="true"
            className="relative hidden flex-col justify-between overflow-hidden border-r border-cyber-line/60 p-12 lg:flex xl:p-16"
          >
            <div className="flex items-center gap-3">
              <ShieldLogo size={44} />
              <span className="font-mono text-sm uppercase tracking-[0.3em] text-cyber-cyan">VulnFollowUp</span>
            </div>

            <div className="max-w-xl animate-fade-up">
              <h2 className="m-0 text-5xl font-black leading-tight text-cyber-text xl:text-6xl">
                Detecta. Prioriza.{' '}
                <span className="bg-gradient-to-r from-cyber-cyan to-cyber-green bg-clip-text text-transparent">
                  Remedia.
                </span>
              </h2>
              <p className="mt-5 text-lg text-cyber-muted">
                Seguimiento del ciclo de vida de cada vulnerabilidad, de la detección al cierre, con CVSS y auditoría.
              </p>

              <div className="glass mt-10 p-5 font-mono text-sm shadow-[0_0_60px_-25px_rgba(34,211,238,0.8)]">
                <div className="mb-3 flex gap-1.5">
                  <span className="h-3 w-3 rounded-full bg-sev-critical/80" />
                  <span className="h-3 w-3 rounded-full bg-sev-medium/80" />
                  <span className="h-3 w-3 rounded-full bg-cyber-green/80" />
                </div>
                <p className="m-0 text-cyber-muted">$ vulnscan --target prod --cvss 3.1</p>
                <p className="m-0 mt-1 text-sev-critical">[CRITICAL] CVE-2026-0142 · 9.8</p>
                <p className="m-0 mt-1 text-sev-high">[HIGH] CVE-2026-1187 · 8.1</p>
                <p className="m-0 mt-1 text-sev-medium">[MEDIUM] CVE-2026-2290 · 5.4</p>
                <p className="m-0 mt-1 text-cyber-green">
                  <TypingText text="> 3 hallazgos enviados a seguimiento" />
                </p>
              </div>
            </div>

            <div className="flex gap-10 font-mono text-xs uppercase tracking-widest text-cyber-muted">
              <span>
                <b className="block text-2xl text-cyber-cyan">JWT</b>sesión firmada
              </span>
              <span>
                <b className="block text-2xl text-cyber-green">RBAC</b>3 roles
              </span>
              <span>
                <b className="block text-2xl text-sev-medium">CVSS</b>3.1 · 4.0
              </span>
            </div>
          </section>

          <section className="flex items-center justify-center px-5 py-10 sm:px-10">
            <form
              onSubmit={handleSubmit}
              noValidate
              className="glass w-full max-w-md animate-fade-up p-7 shadow-[0_0_80px_-25px_rgba(34,211,238,0.7)] sm:p-10"
            >
              <div className="mb-8 flex flex-col items-center text-center lg:items-start lg:text-left">
                <span className="lg:hidden">
                  <ShieldLogo size={72} />
                </span>
                <p className="mt-4 font-mono text-xs uppercase tracking-[0.3em] text-cyber-cyan lg:mt-0">
                  Acceso seguro
                </p>
                <h1 className="m-0 mt-2 text-3xl font-bold text-cyber-text">Iniciar sesión</h1>
                <p className="m-0 mt-2 text-sm text-cyber-muted lg:hidden">
                  <TypingText text="> seguimiento seguro de vulnerabilidades" />
                </p>
              </div>

              <div className="flex flex-col gap-4">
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
                    className="m-0 rounded-lg border border-sev-critical/50 bg-sev-critical/10 px-3 py-2 text-sm text-sev-critical"
                  >
                    {error}
                  </p>
                )}

                <button
                  type="submit"
                  disabled={loading || !username || !password}
                  className="mt-2 flex h-12 cursor-pointer items-center justify-center rounded-xl border-0 bg-gradient-to-r from-cyber-cyan to-cyber-green font-bold uppercase tracking-widest text-cyber-bg transition-all hover:shadow-[0_0_30px_-6px_rgba(34,211,238,0.9)] disabled:cursor-not-allowed disabled:opacity-40"
                >
                  {loading ? <IonSpinner name="dots" aria-label="Entrando" /> : 'Entrar'}
                </button>
              </div>
              <p className="m-0 mt-6 text-center font-mono text-[0.7rem] text-cyber-muted">
                🔒 Conexión protegida · los intentos se registran
              </p>
            </form>
          </section>
        </main>
      </IonContent>
    </IonPage>
  );
}
