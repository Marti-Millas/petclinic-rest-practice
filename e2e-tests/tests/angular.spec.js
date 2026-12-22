const { test, expect } = require('@playwright/test');

test('Angular mostra els owners del backend', async ({ page }) => {
  await page.goto('http://localhost:4200/petclinic/owners');
  await expect(page.getByText('George Franklin')).toBeVisible();
});
