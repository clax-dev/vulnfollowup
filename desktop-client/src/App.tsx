import { IonApp, IonRouterOutlet, IonSpinner, setupIonicReact } from '@ionic/react';
import { IonReactRouter } from '@ionic/react-router';
import { lazy, Suspense } from 'react';
import type { ReactNode } from 'react';
import { Navigate, Route } from 'react-router-dom';

import { CyberBackground } from './components/CyberBackground';
import { AuthProvider } from './context/AuthContext';
import LoginPage from './pages/LoginPage';
import { ProtectedRoute } from './routes/ProtectedRoute';

/* Core CSS required for Ionic components to work properly */
import '@ionic/react/css/core.css';
import '@ionic/react/css/normalize.css';
import '@ionic/react/css/structure.css';
import '@ionic/react/css/typography.css';
import '@ionic/react/css/padding.css';
import '@ionic/react/css/float-elements.css';
import '@ionic/react/css/text-alignment.css';
import '@ionic/react/css/text-transformation.css';
import '@ionic/react/css/flex-utils.css';
import '@ionic/react/css/display.css';
import '@ionic/react/css/palettes/dark.always.css';
import './theme/variables.css';

setupIonicReact();

// Carga diferida: el código de cada página solo se descarga al entrar en ella.
// Como van dentro de <ProtectedRoute>, sin permiso su código ni se pide (= CanMatchFn de Angular).
const VulnerabilityListPage = lazy(() => import('./pages/VulnerabilityListPage'));
const VulnerabilityDetailPage = lazy(() => import('./pages/VulnerabilityDetailPage'));
const VulnerabilityFormPage = lazy(() => import('./pages/VulnerabilityFormPage'));
const UnauthorizedPage = lazy(() => import('./pages/UnauthorizedPage'));

const Loading = (): React.JSX.Element => (
  <div className="ion-text-center ion-padding">
    <IonSpinner aria-label="Cargando" />
  </div>
);
const lazyPage = (page: ReactNode): React.JSX.Element => <Suspense fallback={<Loading />}>{page}</Suspense>;

const App: React.FC = () => (
  <IonApp>
    <CyberBackground />
    <AuthProvider>
      <IonReactRouter>
        <IonRouterOutlet>
          <Route path="/login" element={<LoginPage />} />
          <Route
            path="/vulnerabilities"
            element={<ProtectedRoute>{lazyPage(<VulnerabilityListPage />)}</ProtectedRoute>}
          />
          {/* /new va antes que /:id para que "new" no se lea como un id */}
          <Route
            path="/vulnerabilities/new"
            element={
              <ProtectedRoute roles={['ADMIN', 'ANALYST']}>{lazyPage(<VulnerabilityFormPage />)}</ProtectedRoute>
            }
          />
          <Route
            path="/vulnerabilities/:id"
            element={<ProtectedRoute>{lazyPage(<VulnerabilityDetailPage />)}</ProtectedRoute>}
          />
          <Route path="/unauthorized" element={<ProtectedRoute>{lazyPage(<UnauthorizedPage />)}</ProtectedRoute>} />
          <Route path="/" element={<Navigate to="/vulnerabilities" replace />} />
          <Route path="*" element={<Navigate to="/vulnerabilities" replace />} />
        </IonRouterOutlet>
      </IonReactRouter>
    </AuthProvider>
  </IonApp>
);

export default App;
