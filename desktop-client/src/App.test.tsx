import { render } from '@testing-library/react';
import { expect, test } from 'vitest';

import App from './App';

// Prueba de humo: la app arranca y, sin sesión, muestra el login.
test('renders the login when there is no session', async () => {
  const { findByText } = render(<App />);
  expect(await findByText('Iniciar sesión')).toBeTruthy();
});
