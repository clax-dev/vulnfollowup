import { IonContent, IonPage } from '@ionic/react';
import { useNavigate } from 'react-router-dom';

// Destino del guard cuando el rol no tiene permiso (en Angular, el UrlTree a /unauthorized).
export default function UnauthorizedPage(): React.JSX.Element {
  const navigate = useNavigate();
  return (
    <IonPage>
      <IonContent>
        <main className="flex min-h-full items-center justify-center p-6">
          <div className="glass max-w-md animate-fade-up p-8 text-center">
            <p className="font-mono text-6xl font-bold text-sev-critical drop-shadow-[0_0_16px_rgba(255,77,109,0.7)]">
              403
            </p>
            <h1 className="mt-2 text-xl font-semibold text-cyber-text">Acceso denegado</h1>
            <p className="text-cyber-muted">
              Tu rol no permite esta acción. Si crees que es un error, habla con un administrador.
            </p>
            <button
              type="button"
              onClick={() => navigate('/vulnerabilities', { replace: true })}
              className="mt-4 cursor-pointer rounded-xl border border-cyber-accent/50 bg-cyber-accent/10 px-5 py-2.5 font-semibold text-cyber-accent hover:bg-cyber-accent/20"
            >
              Volver al listado
            </button>
          </div>
        </main>
      </IonContent>
    </IonPage>
  );
}
