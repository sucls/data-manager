import { test, expect } from '@playwright/test';
import type { Page } from '@playwright/test';

function totalTextLocator(page: Page) {
	return page.locator('text=/共 \\d+ 条/').first();
}

async function getTotalText(page: Page) {
	return totalTextLocator(page).textContent();
}

async function getRowCount(page: Page) {
	return page.locator('table tbody tr').count();
}

test.beforeEach(async ({ page }) => {
	await page.goto('/sample/page');
	await expect(page.locator('table tbody tr').first()).toBeVisible();
});

test('loads the CRUD demo table', async ({ page }) => {
	await expect(page.locator('text=基础 CRUD')).toBeVisible();
	const total = await getTotalText(page);
	expect(total).toMatch(/共 \d+ 条记录/);
	expect(await getRowCount(page)).toBeGreaterThan(0);
});

test('filters users by username', async ({ page }) => {
	await page.locator('input[placeholder*="用户名"]').first().fill('user001');
	await page.locator('button:has-text("查询")').click();
	await expect(totalTextLocator(page)).toContainText('共 1 条记录');
	await expect(page.locator('table tbody tr')).toHaveCount(1);
});

test('resets the filter', async ({ page }) => {
	await page.locator('input[placeholder*="用户名"]').first().fill('user001');
	await page.locator('button:has-text("查询")').click();
	await expect(totalTextLocator(page)).toContainText('共 1 条记录');

	await page.locator('button:has-text("重置")').click();
	await expect(totalTextLocator(page)).not.toContainText('共 1 条记录');
	expect(await getRowCount(page)).toBeGreaterThan(1);
});

test('paginates to the next page', async ({ page }) => {
	const next = page.locator('button[title="下一页"]').first();
	await expect(next).toBeEnabled();
	await next.click();
	await page.waitForTimeout(500);
	await expect(page.locator('table tbody tr').first()).toBeVisible();
	expect(await getRowCount(page)).toBeGreaterThan(0);
});

test('creates, edits and deletes a user', async ({ page }) => {
	const testUsername = `pw-test-${Date.now()}`;
	const beforeTotal = await getTotalText(page);
	expect(beforeTotal).toMatch(/共 \d+ 条记录/);

	// Create
	await page.locator('button:has-text("新增")').first().click();
	await page.locator('input[data-fs-control][placeholder="请输入用户名"]').fill(testUsername);
	await page.locator('input[data-fs-control][placeholder="请输入姓名"]').fill('Playwright 测试');
	await page.locator('input[data-fs-control][placeholder="请输入手机号"]').fill('13800138002');
	await page.locator('input[data-fs-control][placeholder="请输入邮箱"]').fill('pw@example.com');
	await page.locator('button:has-text("保存")').click();
	await expect(totalTextLocator(page)).not.toHaveText(beforeTotal as string);
	expect(await getTotalText(page)).toMatch(/共 \d+ 条记录/);

	// Filter to find the new user
	await page.locator('input[placeholder*="用户名"]').first().fill(testUsername);
	await page.locator('button:has-text("查询")').click();
	await expect(page.locator('table tbody tr')).toHaveCount(1);

	// Edit via dialog
	const actions = page.locator('table tbody tr').first().locator('td').last().locator('button');
	await actions.nth(0).click();
	await page.locator('input[data-fs-control][placeholder="请输入姓名"]').fill('Playwright 已更新');
	await page.locator('button:has-text("保存")').click();
	await expect(page.locator('table tbody tr').first()).toContainText('Playwright 已更新');

	// Delete
	await page
		.locator('table tbody tr')
		.first()
		.locator('td')
		.last()
		.locator('button')
		.nth(1)
		.click();
	await page.locator('[role="dialog"] button:has-text("确定")').click();
	await expect(totalTextLocator(page)).toContainText('共 0 条记录');
});
