import { test, expect } from '@playwright/test';

test('readme page renders and is scrollable', async ({ page }) => {
	await page.goto('/tool/guide/readme');
	await expect(page.locator('text=技术栈说明')).toBeVisible();

	const main = page.locator('main');
	await expect(main).toBeVisible();

	const scrollHeight = await main.evaluate((el) => el.scrollHeight);
	const clientHeight = await main.evaluate((el) => el.clientHeight);
	expect(scrollHeight).toBeGreaterThan(clientHeight);
});

test('document page renders', async ({ page }) => {
	await page.goto('/tool/guide/document');
	await expect(page.getByRole('heading', { name: '开发手册' })).toBeVisible();
	await expect(page.getByRole('heading', { name: '环境准备' })).toBeVisible();
});
