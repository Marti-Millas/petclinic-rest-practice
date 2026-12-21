const { test, expect } = require('@playwright/test');

const BASE = 'http://localhost:9966/petclinic';

test.describe('PetClinic - E2E & Swagger UI', () => {
  test('Swagger UI carrega correctament', async ({ page }) => {
    await page.goto(`${BASE}/swagger-ui/index.html`);
    await expect(page).toHaveTitle(/Swagger UI/i);
    await expect(page.getByText('REST Petclinic backend API documentation')).toBeVisible();
    await page.screenshot({ path: 'playwright-report/swagger-ui.png', fullPage: true });
  });

  test('Actuator Health respon UP', async ({ request }) => {
    const res = await request.get(`${BASE}/actuator/health`);
    expect(res.status()).toBe(200);
    const body = await res.json();
    expect(body.status).toBe('UP');
  });

  test('GET /api/owners retorna llista JSON', async ({ request }) => {
    const res = await request.get(`${BASE}/api/owners`);
    expect(res.status()).toBe(200);
    const owners = await res.json();
    expect(Array.isArray(owners)).toBeTruthy();
    expect(owners.length).toBeGreaterThan(0);
  });

  test('GET /api/owners/99999999 retorna 404', async ({ request }) => {
    const res = await request.get(`${BASE}/api/owners/99999999`);
    expect(res.status()).toBe(404);
  });
});
