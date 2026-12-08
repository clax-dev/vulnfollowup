import { expect, test } from '@playwright/test';

// Sin sesión, una ruta protegida redirige al login conservando el destino en returnUrl.
test('redirects to login with returnUrl when there is no session', async ({ page }) => {
  await page.goto('/vulnerabilities/new');
  await expect(page).toHaveURL(/\/login\?returnUrl=%2Fvulnerabilities%2Fnew/);
  await expect(page.getByRole('heading', { name: 'Iniciar sesión' })).toBeVisible();
});
